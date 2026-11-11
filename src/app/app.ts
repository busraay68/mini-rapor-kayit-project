import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import {
  CevapKaydi,
  RaporGuncelleme,
  RaporKayitApiService,
  RaporKaydi,
  Referans,
  Sayfa,
  YeniRapor,
  Durum,
  GirisYanit,
} from './rapor-kayit-api.service';

import { TableModule } from 'primeng/table';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { DialogModule } from 'primeng/dialog';
import { CheckboxModule } from 'primeng/checkbox';
import { ToastModule } from 'primeng/toast';
import { ButtonModule } from 'primeng/button';
import { ConfirmationService, MessageService } from 'primeng/api';
import { debounceTime, merge, map, switchMap, catchError, of, forkJoin } from 'rxjs';
import { SelectModule } from 'primeng/select';
import { DatePickerModule } from 'primeng/datepicker';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    TableModule,
    ConfirmDialogModule,
    DialogModule,
    CheckboxModule,
    ToastModule,
    ButtonModule,
    SelectModule,
    DatePickerModule,
    InputTextModule,
    TextareaModule,
  ],
  providers: [ConfirmationService, MessageService],
  templateUrl: './app.html',
})
export class AppComponent implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly api = inject(RaporKayitApiService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly confirmationService = inject(ConfirmationService);
  private readonly messageService = inject(MessageService);

  readonly loginForm = this.formBuilder.nonNullable.group({
    kullaniciKoduOrTc: ['', Validators.required],
    sifre: ['', Validators.required],
  });

  kullanici: GirisYanit | null = null;
  oturumKontrolEdiliyor = true;
  girisYukleniyor = false;

  readonly queryForm = this.formBuilder.group({
    raporKayitNo: [''],
    vergiKimlikNo: ['', Validators.pattern(/^\d{10}$/)],
    tcKimlikNo: ['', Validators.pattern(/^\d{11}$/)],
    baslangicTarihi: [''],
    bitisTarihi: [''],
    anaRaporTuruId: [''],
    raporTuruId: [''],
    durum: [''],
  });

  readonly createForm = this.formBuilder.nonNullable.group({
    vergiKimlikNo: ['', Validators.pattern(/^\d{10}$/)],
    tcKimlikNo: ['', Validators.pattern(/^\d{11}$/)],
    unvan: ['', [Validators.required, Validators.maxLength(120)]],
    vergiKoduId: ['', Validators.required],
    anaRaporTuruId: ['', Validators.required],
    raporTuruId: ['', Validators.required],
    duzenlemeTarihi: ['', Validators.required],
    raporTarihi: ['', Validators.required],
    raporNumarasi: ['', [Validators.required, Validators.maxLength(50)]],
    aciklama: ['', Validators.maxLength(255)],
  });

  readonly updateForm = this.formBuilder.nonNullable.group({
    vergiKimlikNo: ['', Validators.pattern(/^\d{10}$/)],
    tcKimlikNo: ['', Validators.pattern(/^\d{11}$/)],
    unvan: ['', [Validators.required, Validators.maxLength(120)]],
    vergiKoduId: [{ value: '', disabled: true }, Validators.required],
    anaRaporTuruId: [{ value: '', disabled: true }, Validators.required],
    raporTuruId: [{ value: '', disabled: true }, Validators.required],
    duzenlemeTarihi: ['', Validators.required],
    aciklama: ['', Validators.maxLength(255)],
  });

  readonly answerForm = this.formBuilder.nonNullable.group({
    cevapNumarasi: ['', [Validators.required, Validators.maxLength(20)]],
    cevapTarihi: [this.bugununTarihi(), Validators.required],
    sonuc: ['', [Validators.required, Validators.maxLength(255)]],
  });

  readonly durumlar = ['KAYITLI', 'CEVAPLANDI', 'IPTAL', 'TAHAKKUK_KESILDI'];
  readonly sutunlar = [
    'Seç',
    'Rapor Kayıt No',
    'Vergi Kimlik No',
    'T.C. Kimlik No',
    'Ünvan',
    'Düzenleme Tarihi',
    'Vergi Kodu',
    'Vergi Adı',
    'Ana Rapor Türü',
    'Rapor Türü',
    'Tahakkuk Fiş No',
    'Durum',
  ];

  anaTurListesi: Referans[] = [];
  raporTurleri: Referans[] = [];
  sorguRaporTurleri: Referans[] = [];
  vergiKodlari: Referans[] = [];

  sonuc: Sayfa<RaporKaydi> | null = null;
  seciliKayit: RaporKaydi | null = null;

  sorgulandi = false;
  yukleniyor = false;
  formAcik = false;
  configDialogAcik = false;
  detayDialogAcik = false;
  guncelleDialogAcik = false;
  cevapDialogAcik = false;

  page = 0;
  size = 10;

  gorunenSutunlar = new Set(this.sutunlar);
  goruntulemeKaydi: RaporKaydi | null = null;
  bugun = new Date();

  unvanOtomatik = false;
  guncellemeUnvanOtomatik = false;

  get seciliKayitAktif(): boolean {
    return !!this.seciliKayit && this.seciliKayit.durum === 'KAYITLI';
  }

  get goruntulemeyeUygun(): boolean {
    return !!this.seciliKayit;
  }

  get guncellemeyeUygun(): boolean {
    return !!this.seciliKayit && this.seciliKayit.durum === 'KAYITLI';
  }

  get cevapKaydinaUygun(): boolean {
    return (
      this.guncellemeyeUygun &&
      (this.seciliKayit?.anaRaporTuruAdi || '').toLocaleLowerCase('tr-TR') === 'teftiş raporu'
    );
  }

  get tahakkukaUygun(): boolean {
    return this.seciliKayitAktif;
  }

  get iptaleUygun(): boolean {
    return this.seciliKayitAktif;
  }

  ngOnInit(): void {
    // Sayfa yenilendiğinde sunucudaki oturumu doğrula.
    this.api.oturum().subscribe({
      next: (kullanici) => {
        this.kullanici = kullanici;
        this.oturumKontrolEdiliyor = false;
        this.referanslariYukle();
        this.cdr.markForCheck();
      },
      error: () => {
        this.kullanici = null;
        this.oturumKontrolEdiliyor = false;
        this.cdr.markForCheck();
      },
    });

    this.createForm.controls.anaRaporTuruId.valueChanges.subscribe((id) => {
      this.raporTurleri = [];
      this.createForm.controls.raporTuruId.setValue('');
      if (id) {
        this.api.raporTurleri(id).subscribe({
          next: (x) => { this.raporTurleri = x; this.cdr.markForCheck(); },
          error: (e) => this.apiHata(e),
        });
      }
    });

    this.queryForm.controls.anaRaporTuruId.valueChanges.subscribe((id) => {
      this.sorguRaporTurleri = [];
      this.queryForm.controls.raporTuruId.setValue('');
      if (id) {
        this.api.raporTurleri(id).subscribe({
          next: (x) => { this.sorguRaporTurleri = x; this.cdr.markForCheck(); },
          error: (e) => this.apiHata(e),
        });
      }
    });

    const watchKimlik = (form: typeof this.createForm | typeof this.updateForm) => {
      merge(
        form.controls.vergiKimlikNo.valueChanges.pipe(map(() => 'vergiKimlikNo' as const)),
        form.controls.tcKimlikNo.valueChanges.pipe(map(() => 'tcKimlikNo' as const)),
      )
        .pipe(
          debounceTime(400),

          switchMap((alan) => {
            const numara = form.controls[alan].value.trim();

            const gecerli =
              alan === 'vergiKimlikNo' ? /^\d{10}$/.test(numara) : /^\d{11}$/.test(numara);

            if (!gecerli) {
              return of(null);
            }

            const kriter =
              alan === 'vergiKimlikNo' ? { vergiKimlikNo: numara } : { tcKimlikNo: numara };

            return this.api.kimlikBul(kriter).pipe(
              catchError((error: HttpErrorResponse) => {
                console.error('Kimlik sorgulama hatası:', error);

                let mesaj = 'Ünvan sorgulanamadı.';

                if (error.status === 0) {
                  mesaj = 'Backend bağlantısı veya CORS hatası.';
                } else if (error.status === 404) {
                  return of(null);
                } else if (error.status === 400) {
                  mesaj = 'Kimlik numarası geçersiz.';
                } else {
                  mesaj = `Kimlik sorgusu başarısız. HTTP: ${error.status}`;
                }

                this.messageService.add({
                  severity: 'warn',
                  summary: 'Ünvan Sorgulama',
                  detail: mesaj
                });

                this.cdr.markForCheck();
                return of(null);
              })
            );
          }),
        )
        .subscribe((kimlik) => {
          const otomatik = !!kimlik?.unvan;

          form.controls.unvan.setValue(kimlik?.unvan || '');

          if (form === this.createForm) {
            this.unvanOtomatik = otomatik;
          } else {
            this.guncellemeUnvanOtomatik = otomatik;
          }

          this.cdr.markForCheck();
        });
    };

    watchKimlik(this.createForm);
    watchKimlik(this.updateForm);
  }

  private referanslariYukle(): void {
    this.api.anaTurler().subscribe({
      next: (x) => {
        this.anaTurListesi = x;
        this.cdr.markForCheck();
      },
      error: (e) => this.apiHata(e),
    });
    this.api.vergiKodlari().subscribe({
      next: (x) => {
        this.vergiKodlari = x;
        this.cdr.markForCheck();
      },
      error: (e) => this.apiHata(e),
    });
  }

  girisYap(): void {
    if (this.loginForm.invalid || this.girisYukleniyor) {
      this.loginForm.markAllAsTouched();
      return;
    }

    this.girisYukleniyor = true;
    this.cdr.markForCheck();
    this.api.giris(this.loginForm.getRawValue()).subscribe({
      next: (kullanici) => {
        this.kullanici = kullanici;
        this.girisYukleniyor = false;
        this.loginForm.controls.sifre.reset();
        this.referanslariYukle();
        this.cdr.markForCheck();
      },
      error: (error: HttpErrorResponse) => {
        this.girisYukleniyor = false;
        this.hataGoster(error.status === 401
          ? 'Kullanıcı kodu / TCKN veya şifre hatalı.'
          : `Giriş başarısız. HTTP: ${error.status}`);
        this.cdr.markForCheck();
      },
    });
  }

  cikisYap(): void {
    this.api.cikis().subscribe({
      next: () => {
        this.kullanici = null;
        this.loginForm.reset();
        this.formAcik = false;
        this.detayDialogAcik = false;
        this.guncelleDialogAcik = false;
        this.cevapDialogAcik = false;
        this.temizle();
        this.cdr.markForCheck();
      },
      error: (error) => this.apiHata(error),
    });
  }

  sorgula(page = 0): void {
    const f = this.queryForm.getRawValue();

    if (f.vergiKimlikNo && !/^\d{10}$/.test(f.vergiKimlikNo)) {
      this.hataGoster('Vergi Kimlik No 10 haneli olmalıdır.');
      return;
    }

    if (f.tcKimlikNo && !/^\d{11}$/.test(f.tcKimlikNo)) {
      this.hataGoster('T.C. Kimlik No 11 haneli olmalıdır.');
      return;
    }

    if (f.baslangicTarihi && f.bitisTarihi && f.baslangicTarihi > f.bitisTarihi) {
      this.hataGoster('Başlangıç tarihi, bitiş tarihinden sonra olamaz.');
      return;
    }

    this.seciliKayit = null;
    this.page = page;
    this.yukleniyor = true;
    this.sorgulandi = true;

    this.api
      .sorgula(
        {
          raporKayitNo: f.raporKayitNo || '',
          vergiKimlikNo: f.vergiKimlikNo || '',
          tcKimlikNo: f.tcKimlikNo || '',
          duzenlemeTarihiBaslangic: f.baslangicTarihi || '',
          duzenlemeTarihiBitis: f.bitisTarihi || '',
          anaRaporTuruId: f.anaRaporTuruId || '',
          raporTuruId: f.raporTuruId || '',
          durum: (f.durum || '') as Durum | '',
        },
        page,
        this.size,
      )
      .subscribe({
        next: (response) => {
          const veri = response as Sayfa<RaporKaydi> & {
            page?: {
              number: number;
              size: number;
              totalElements: number;
              totalPages: number;
            };
          };

          this.sonuc = {
            content: veri.content ?? [],
            number: veri.number ?? veri.page?.number ?? page,
            size: veri.size ?? veri.page?.size ?? this.size,
            totalElements: veri.totalElements ?? veri.page?.totalElements ?? 0,
            totalPages: veri.totalPages ?? veri.page?.totalPages ?? 0,
          };

          this.page = this.sonuc.number;
          this.yukleniyor = false;
          this.cdr.markForCheck();
        },
        error: (error) => {
          this.yukleniyor = false;
          this.apiHata(error);
          this.cdr.markForCheck();
        },
      });
  }

  temizle(): void {
    this.queryForm.reset();
    this.sonuc = null;
    this.seciliKayit = null;
    this.sorgulandi = false;
  }

  kayitSec(kayit: RaporKaydi): void {
    this.seciliKayit = kayit;
  }

  yeniKayit(): void {
    this.bugun = new Date();
    this.unvanOtomatik = false;
    this.createForm.reset({
      vergiKimlikNo: '',
      tcKimlikNo: '',
      unvan: '',
      vergiKoduId: '',
      anaRaporTuruId: '',
      raporTuruId: '',
      duzenlemeTarihi: this.bugununTarihi(),
      raporTarihi: '',
      raporNumarasi: '',
      aciklama: '',
    });
    this.formAcik = true;
  }

  kaydet(): void {
    const form = this.createForm.getRawValue();

    if (!form.vergiKimlikNo && !form.tcKimlikNo) {
      this.hataGoster('VKN veya TCKN alanlarından en az biri doldurulmalıdır.');
      return;
    }

    if (this.createForm.invalid) {
      this.createForm.markAllAsTouched();
      this.hataGoster('Lütfen zorunlu alanları ve kimlik numaralarını kontrol edin.');
      return;
    }

    if (form.duzenlemeTarihi > this.bugununTarihi()) {
      this.hataGoster('Düzenleme tarihi gelecekte olamaz.');
      return;
    }

    if (form.raporTarihi > this.bugununTarihi()) {
      this.hataGoster('Rapor tarihi gelecekte olamaz.');
      return;
    }

    if (form.raporTarihi > form.duzenlemeTarihi) {
      this.hataGoster('Rapor tarihi düzenleme tarihinden sonra olamaz.');
      return;
    }

    this.confirmationService.confirm({
      header: 'Kayıt Onayı',
      message: 'Rapor kaydını oluşturmak istiyor musunuz?',
      acceptLabel: 'Evet',
      rejectLabel: 'Vazgeç',

      accept: () => {
        const request: YeniRapor = {
          ...form,
          vergiKimlikNo: form.vergiKimlikNo || null,
          tcKimlikNo: form.tcKimlikNo || null,
          raporTarihi: form.raporTarihi || null,
          raporNumarasi: form.raporNumarasi || null,
          aciklama: form.aciklama || null,
        };

        this.yukleniyor = true;

        this.api.ekle(request).subscribe({
          next: (kayit) => {
            this.yukleniyor = false;
            this.formAcik = false;

            this.basariGoster(`${kayit.raporKayitNo} numaralı kayıt oluşturuldu.`);

            this.queryForm.reset();
            this.queryForm.patchValue({ raporKayitNo: kayit.raporKayitNo });
            this.sorgula(0);

            this.cdr.markForCheck();
          },

          error: (error) => {
            this.yukleniyor = false;
            this.apiHata(error);
            this.cdr.markForCheck();
          },
        });
      },
    });
  }

  setSize(value: string): void {
    this.size = Number(value);
    this.sorgula(0);
  }

  sutunGorunurlugunuDegistir(sutun: string): void {
    const next = new Set(this.gorunenSutunlar);
    if (next.has(sutun)) {
      if (next.size === 1) return;
      next.delete(sutun);
    } else {
      next.add(sutun);
    }
    this.gorunenSutunlar = next;
  }

  goruntule(): void {
    if (!this.goruntulemeyeUygun || !this.seciliKayit) return;
    this.yukleniyor = true;
    this.api.goruntule(this.seciliKayit.id).subscribe({
      next: (kayit) => {
        this.goruntulemeKaydi = kayit;
        this.yukleniyor = false;
        this.detayDialogAcik = true;
        this.cdr.markForCheck();
      },
      error: (e) => {
        this.apiHata(e);
        this.yukleniyor = false;
        this.cdr.markForCheck();
      },
    });
  }

  duzenlemeAc(): void {
    if (!this.guncellemeyeUygun || !this.seciliKayit) return;
    const kayit = this.seciliKayit;
    this.updateForm.reset({
      vergiKimlikNo: kayit.vergiKimlikNo || '',
      tcKimlikNo: kayit.tcKimlikNo || '',
      unvan: kayit.unvan || '',
      vergiKoduId: '',
      anaRaporTuruId: '',
      raporTuruId: '',
      duzenlemeTarihi: kayit.duzenlemeTarihi || '',
      aciklama: kayit.aciklama || '',
    });
    this.yukleniyor = true;

    forkJoin({ anaTurler: this.api.anaTurler(), vergiKodlari: this.api.vergiKodlari() }).subscribe({
      next: ({ anaTurler, vergiKodlari }) => {
        const anaTur = anaTurler.find((tur) => tur.ad === kayit.anaRaporTuruAdi);
        const vergiKodu = vergiKodlari.find((kod) => kod.kod === kayit.vergiKodu);
        if (!anaTur || !vergiKodu) {
          this.yukleniyor = false;
          this.hataGoster('Kayıt için rapor türü veya vergi kodu eşleştirilemedi.');
          this.cdr.markForCheck();
          return;
        }
        this.updateForm.patchValue({ anaRaporTuruId: anaTur.id, vergiKoduId: vergiKodu.id });
        this.api.raporTurleri(anaTur.id).subscribe({
          next: (raporTurleri) => {
            const raporTuru = raporTurleri.find((tur) => tur.ad === kayit.raporTuruAdi);
            this.yukleniyor = false;
            if (!raporTuru) {
              this.hataGoster('Kayıt için rapor türü eşleştirilemedi.');
              return;
            }
            this.raporTurleri = raporTurleri;
            this.updateForm.controls.raporTuruId.setValue(raporTuru.id);
            this.guncelleDialogAcik = true;
            this.cdr.markForCheck();
          },
          error: (error) => {
            this.yukleniyor = false;
            this.apiHata(error);
            this.cdr.markForCheck();
          },
        });
      },
      error: (error) => {
        this.yukleniyor = false;
        this.apiHata(error);
        this.cdr.markForCheck();
      },
    });
  }

  guncelle(): void {
    if (!this.seciliKayit || this.updateForm.invalid) {
      this.updateForm.markAllAsTouched();
      this.hataGoster('Zorunlu alanları ve biçimleri kontrol edin.');
      return;
    }
    const form = this.updateForm.getRawValue();
    if (!form.vergiKimlikNo && !form.tcKimlikNo) {
      this.hataGoster('Vergi Kimlik No veya T.C. Kimlik No alanlarından en az biri girilmelidir.');
      return;
    }
    const request: RaporGuncelleme = {
      ...form,
      vergiKimlikNo: form.vergiKimlikNo || null,
      tcKimlikNo: form.tcKimlikNo || null,
      aciklama: form.aciklama || null,
    };
    this.yukleniyor = true;
    this.api.guncelle(this.seciliKayit.id, request).subscribe({
      next: () => {
        this.guncelleDialogAcik = false;
        this.basariGoster('Rapor kaydı güncellendi.');
        this.sorgula(this.page);
        this.cdr.markForCheck();
      },
      error: (error) => {
        this.apiHata(error);
        this.yukleniyor = false;
        this.cdr.markForCheck();
      },
    });
  }

  cevapKaydiAc(): void {
    if (!this.cevapKaydinaUygun) return;
    this.answerForm.reset({ cevapNumarasi: '', cevapTarihi: this.bugununTarihi(), sonuc: '' });
    this.cevapDialogAcik = true;
  }

  cevapKaydet(): void {
    if (!this.seciliKayit || this.answerForm.invalid) {
      this.answerForm.markAllAsTouched();
      this.hataGoster('Cevap numarası, cevap tarihi ve sonuç alanlarını kontrol edin.');
      return;
    }
    if (this.answerForm.controls.cevapTarihi.value > this.bugununTarihi()) {
      this.hataGoster('Cevap tarihi ileri bir tarih olamaz.');
      return;
    }
    if (
      this.seciliKayit?.raporTarihi &&
      this.answerForm.controls.cevapTarihi.value < this.seciliKayit.raporTarihi
    ) {
      this.hataGoster('Cevap tarihi rapor tarihinden önce olamaz.');
      return;
    }
    const request: CevapKaydi = this.answerForm.getRawValue();
    this.yukleniyor = true;
    this.api.cevapKaydet(this.seciliKayit.id, request).subscribe({
      next: () => {
        this.cevapDialogAcik = false;
        this.basariGoster('Cevap kaydı oluşturuldu.');
        this.sorgula(this.page);
        this.cdr.markForCheck();
      },
      error: (error) => {
        this.apiHata(error);
        this.yukleniyor = false;
        this.cdr.markForCheck();
      },
    });
  }

  tahakkukKes(): void {
    if (!this.tahakkukaUygun || !this.seciliKayit) return;
    this.confirmationService.confirm({
      header: 'Tahakkuk Onayı',
      message: 'Seçili rapor için tahakkuk kesmek istiyor musunuz?',
      acceptLabel: 'Tahakkuk Kes',
      rejectLabel: 'Vazgeç',
      accept: () => {
        this.yukleniyor = true;
        this.api.tahakkukKes(this.seciliKayit!.id).subscribe({
          next: (sonuc) => {
            this.basariGoster(
              `Tahakkuk oluşturuldu${sonuc.tahakkukFisNo ? `: ${sonuc.tahakkukFisNo}` : '.'}`,
            );
            this.sorgula(this.page);
            this.cdr.markForCheck();
          },
          error: (error) => {
            this.apiHata(error);
            this.yukleniyor = false;
            this.cdr.markForCheck();
          },
        });
      },
    });
  }

  iptalOnayi(): void {
    if (!this.iptaleUygun || !this.seciliKayit) return;
    this.confirmationService.confirm({
      header: 'İptal Onayı',
      message: `${this.seciliKayit.raporKayitNo} numaralı rapor kaydını iptal etmek istiyor musunuz?`,
      acceptLabel: 'İptal Et',
      rejectLabel: 'Vazgeç',
      accept: () => {
        this.yukleniyor = true;
        this.api.iptalEt(this.seciliKayit!.id).subscribe({
          next: () => {
            this.basariGoster('Rapor kaydı iptal edildi.');
            this.sorgula(this.page);
            this.cdr.markForCheck();
          },
          error: (error) => {
            this.apiHata(error);
            this.yukleniyor = false;
            this.cdr.markForCheck();
          },
        });
      },
    });
  }

  hataGoster(mesaj: string): void {
    this.messageService.clear();
    this.messageService.add({ severity: 'error', summary: 'Hata', detail: mesaj });
    this.cdr.markForCheck();
  }

  basariGoster(mesaj: string): void {
    this.messageService.clear();
    this.messageService.add({ severity: 'success', summary: 'İşlem Başarılı', detail: mesaj });
    this.cdr.markForCheck();
  }

  private apiHata(error: HttpErrorResponse): void {
    console.error('API Hatası:', error);
    if (error.status === 401) {
      this.kullanici = null;
      this.hataGoster('Oturum sona erdi. Lütfen yeniden giriş yapınız.');
      this.cdr.markForCheck();
      return;
    }

    const mesaj =
      error.error?.mesaj ||
      error.error?.detail ||
      error.error?.message;

    if (error.status === 0) {
      this.hataGoster('İstek engellendi veya sunucuya ulaşılamadı. Console bölümünü kontrol edin.');
      return;
    }

    this.hataGoster(mesaj || `İşlem başarısız. HTTP hata kodu: ${error.status}`);
  }

  private bugununTarihi(): string {
    const date = new Date();
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
  }
}
