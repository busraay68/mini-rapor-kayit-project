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
import { MultiSelectModule } from 'primeng/multiselect';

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
    MultiSelectModule,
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
    kullaniciKodu: ['', Validators.required],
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

    vergiKoduId: ['', Validators.required],
    anaRaporTuruId: ['', Validators.required],
    raporTuruId: ['', Validators.required],

    duzenlemeTarihi: ['', Validators.required],
    raporTarihi: ['', Validators.required],
    raporNumarasi: ['', [Validators.required, Validators.maxLength(50)]],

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
  guncellemeRaporTurleri: Referans[] = [];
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

  secilenSutunlar: string[] = this.sutunlar.slice(1);

  sutunSecimiDegisti(secilenler: string[]): void {
    this.gorunenSutunlar = new Set(['Seç', ...secilenler]);

    this.cdr.markForCheck();
  }

  goruntulemeKaydi: RaporKaydi | null = null;
  bugun = new Date();
  bugunTarih = this.bugununTarihi();

  unvanOtomatik = false;
  guncellemeUnvanOtomatik = false;

  cevapRapor: RaporKaydi | null = null;
  cevapBugunTarihi = this.bugununTarihi();

  iptalDialogAcik = false;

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
    return (
      !!this.seciliKayit &&
      ['KAYITLI', 'CEVAPLANDI'].includes(this.seciliKayit.durum) &&
      !this.seciliKayit.tahakkukFisNo
    );
  }

  get iptaleUygun(): boolean {
    return this.seciliKayitAktif;
  }

  ngOnInit(): void {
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

    this.createForm.controls.anaRaporTuruId.valueChanges
      .pipe(
        switchMap((id) => {
          this.raporTurleri = [];
          this.createForm.controls.raporTuruId.setValue('', { emitEvent: false });
          return id ? this.api.raporTurleri(id) : of([] as Referans[]);
        }),
      )
      .subscribe({
        next: (turler) => {
          this.raporTurleri = turler;
          this.cdr.markForCheck();
        },
        error: (error) => this.apiHata(error),
      });

    this.updateForm.controls.anaRaporTuruId.valueChanges
      .pipe(
        switchMap((id) => {
          this.guncellemeRaporTurleri = [];
          this.updateForm.controls.raporTuruId.setValue('', {
            emitEvent: false,
          });

          return id ? this.api.raporTurleri(id) : of([] as Referans[]);
        }),
      )
      .subscribe({
        next: (turler) => {
          this.guncellemeRaporTurleri = turler;
          this.cdr.markForCheck();
        },
        error: (error) => this.apiHata(error),
      });

    this.queryForm.controls.anaRaporTuruId.valueChanges.subscribe((id) => {
      this.sorguRaporTurleri = [];
      this.queryForm.controls.raporTuruId.setValue('');
      if (id) {
        this.api.raporTurleri(id).subscribe({
          next: (x) => {
            this.sorguRaporTurleri = x;
            this.cdr.markForCheck();
          },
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
              return of({ alan, kimlik: null });
            }

            const kriter =
              alan === 'vergiKimlikNo' ? { vergiKimlikNo: numara } : { tcKimlikNo: numara };

            return this.api.kimlikBul(kriter).pipe(
              map((kimlik) => ({ alan, kimlik })),
              catchError((error: HttpErrorResponse) => {
                if (error.status !== 404) {
                  const mesaj =
                    error.status === 0
                      ? 'Backend bağlantısı veya CORS hatası.'
                      : error.status === 400
                        ? 'Kimlik numarası geçersiz.'
                        : `Kimlik sorgusu başarısız. HTTP: ${error.status}`;

                  this.messageService.add({
                    severity: 'warn',
                    summary: 'Kimlik Sorgulama',
                    detail: mesaj,
                  });
                }
                return of({ alan, kimlik: null });
              }),
            );
          }),
        )
        .subscribe(({ alan, kimlik }) => {
          const oncekiOtomatik =
            form === this.createForm ? this.unvanOtomatik : this.guncellemeUnvanOtomatik;
          const otomatik = !!kimlik?.unvan;

          if (otomatik && kimlik) {
            form.controls.unvan.setValue(kimlik.unvan, { emitEvent: false });

            if (alan === 'vergiKimlikNo' && kimlik.tcKimlikNo !== undefined) {
              form.controls.tcKimlikNo.setValue(kimlik.tcKimlikNo ?? '', { emitEvent: false });
            }

            if (alan === 'tcKimlikNo' && kimlik.vergiKimlikNo !== undefined) {
              form.controls.vergiKimlikNo.setValue(kimlik.vergiKimlikNo ?? '', {
                emitEvent: false,
              });
            }
          } else if (oncekiOtomatik) {
            form.controls.unvan.setValue('', { emitEvent: false });
          }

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
        this.hataGoster(
          error.status === 401
            ? 'Kullanıcı kodu veya şifre hatalı.'
            : `Giriş başarısız. HTTP: ${error.status}`,
        );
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
    this.bugun = new Date();
    this.bugunTarih = this.bugununTarihi();
    const f = this.queryForm.getRawValue();

    if (f.vergiKimlikNo && !/^\d{10}$/.test(f.vergiKimlikNo)) {
      this.hataGoster('Vergi Kimlik No 10 haneli olmalıdır.');
      return;
    }

    if (f.tcKimlikNo && !/^\d{11}$/.test(f.tcKimlikNo)) {
      this.hataGoster('T.C. Kimlik No 11 haneli olmalıdır.');
      return;
    }

    const tarihler = [f.baslangicTarihi, f.bitisTarihi].filter((tarih): tarih is string => !!tarih);

    if (tarihler.some((tarih) => !this.tarihGecerliMi(tarih))) {
      this.hataGoster('Lütfen geçerli bir tarih giriniz.');
      return;
    }

    if (tarihler.some((tarih) => tarih > this.bugunTarih)) {
      this.hataGoster('Gelecek tarihli raporlar sorgulanamaz.');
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
    this.bugunTarih = this.bugununTarihi();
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

    if (!form.vergiKimlikNo) {
      this.hataGoster('Vergi Kimlik No zorunludur. TCKN girildiyse ilgili VKN de bulunmalıdır.');
      return;
    }

    if (this.createForm.invalid) {
      this.createForm.markAllAsTouched();
      this.hataGoster('Lütfen zorunlu alanları ve kimlik numaralarını kontrol edin.');
      return;
    }

    if (!this.tarihGecerliMi(form.duzenlemeTarihi) || !this.tarihGecerliMi(form.raporTarihi)) {
      this.hataGoster('Düzenleme ve rapor tarihleri geçerli olmalıdır.');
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
            this.queryForm.patchValue({ raporKayitNo: kayit.raporKayitNo }, { emitEvent: false });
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

    this.yukleniyor = true;

    forkJoin({
      kayit: this.api.goruntule(this.seciliKayit.id),
      anaTurler: this.api.anaTurler(),
      vergiKodlari: this.api.vergiKodlari(),
    }).subscribe({
      next: ({ kayit, anaTurler, vergiKodlari }) => {
        if (kayit.durum !== 'KAYITLI') {
          this.yukleniyor = false;
          this.hataGoster('Bu rapor güncellenemez.');
          this.sorgula(this.page);
          return;
        }

        const anaTur = anaTurler.find((x) => x.ad === kayit.anaRaporTuruAdi);

        const vergiKodu = vergiKodlari.find((x) => x.kod === kayit.vergiKodu);

        if (!anaTur || !vergiKodu) {
          this.yukleniyor = false;
          this.hataGoster('Rapor türü veya vergi kodu bulunamadı.');
          return;
        }

        this.anaTurListesi = anaTurler;
        this.vergiKodlari = vergiKodlari;

        this.api.raporTurleri(anaTur.id).subscribe({
          next: (turler) => {
            const raporTuru = turler.find((x) => x.ad === kayit.raporTuruAdi);

            this.yukleniyor = false;

            if (!raporTuru) {
              this.hataGoster('Rapor türü eşleştirilemedi.');
              return;
            }

            this.guncellemeRaporTurleri = turler;

            this.updateForm.reset(
              {
                vergiKimlikNo: String(kayit.vergiKimlikNo ?? '').replace(/\s/g, ''),
                tcKimlikNo: String(kayit.tcKimlikNo ?? '').replace(/\s/g, ''),
                unvan: kayit.unvan || '',
                vergiKoduId: vergiKodu.id,
                anaRaporTuruId: anaTur.id,
                raporTuruId: raporTuru.id,
                duzenlemeTarihi: kayit.duzenlemeTarihi || '',
                raporTarihi: kayit.raporTarihi || '',
                raporNumarasi: kayit.raporNumarasi || '',
                aciklama: kayit.aciklama || '',
              },
              { emitEvent: false },
            );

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
    if (!this.guncellemeyeUygun || !this.seciliKayit || this.yukleniyor) {
      return;
    }

    if (this.updateForm.invalid) {
      this.updateForm.markAllAsTouched();

      const hataliAlanlar = Object.entries(this.updateForm.controls)
        .filter(([, kontrol]) => kontrol.invalid)
        .map(([alan]) => alan)
        .join(', ');

      this.hataGoster(`Şu alanları kontrol edin: ${hataliAlanlar}`);
      return;
    }

    const form = this.updateForm.getRawValue();

    if (!form.vergiKimlikNo) {
      this.hataGoster('Vergi Kimlik No zorunludur. TCKN girildiyse ilgili VKN de bulunmalıdır.');
      return;
    }

    if (!form.unvan.trim()) {
      this.hataGoster('Ünvan boş olamaz.');
      return;
    }

    if (!this.tarihGecerliMi(form.duzenlemeTarihi) || !this.tarihGecerliMi(form.raporTarihi)) {
      this.hataGoster('Düzenleme ve rapor tarihleri geçerli olmalıdır.');
      return;
    }

    if (form.duzenlemeTarihi > this.bugununTarihi() || form.raporTarihi > this.bugununTarihi()) {
      this.hataGoster('Tarihler ileri bir tarih olamaz.');
      return;
    }

    const id = this.seciliKayit.id;

    const request: RaporGuncelleme = {
      ...form,
      vergiKimlikNo: form.vergiKimlikNo || null,
      tcKimlikNo: form.tcKimlikNo || null,
      unvan: form.unvan.trim(),
      aciklama: form.aciklama || null,
    };

    this.confirmationService.confirm({
      header: 'Güncelleme Onayı',
      message: 'Seçili rapor kaydını güncellemek istiyor musunuz?',
      acceptLabel: 'Evet',
      rejectLabel: 'Hayır',

      accept: () => {
        this.yukleniyor = true;

        this.api.guncelle(id, request).subscribe({
          next: () => {
            this.yukleniyor = false;
            this.guncelleDialogAcik = false;
            this.basariGoster('Rapor kaydı başarıyla güncellendi.');
            this.sorgula(this.page);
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

  cevapKaydiAc(): void {
    if (!this.cevapKaydinaUygun || !this.seciliKayit || this.yukleniyor) {
      return;
    }

    this.yukleniyor = true;

    this.api.goruntule(this.seciliKayit.id).subscribe({
      next: (kayit) => {
        this.yukleniyor = false;

        if (
          kayit.durum !== 'KAYITLI' ||
          kayit.anaRaporTuruAdi !== 'Teftiş Raporu' ||
          kayit.cevapKayit
        ) {
          this.hataGoster('Bu rapora cevap kaydı yapılamaz.');
          this.sorgula(this.page);
          return;
        }

        this.cevapRapor = kayit;
        this.cevapBugunTarihi = this.bugununTarihi();

        this.answerForm.reset({
          cevapNumarasi: '',
          cevapTarihi: this.cevapBugunTarihi,
          sonuc: '',
        });

        this.cevapDialogAcik = true;
        this.cdr.markForCheck();
      },
      error: (error) => {
        this.yukleniyor = false;
        this.apiHata(error);
        this.cdr.markForCheck();
      },
    });
  }

  cevapKaydet(): void {
    const kayit = this.cevapRapor;

    if (!kayit || this.yukleniyor) return;

    const form = this.answerForm.getRawValue();

    if (this.answerForm.invalid || !form.cevapNumarasi.trim() || !form.sonuc.trim()) {
      this.answerForm.markAllAsTouched();
      this.hataGoster('Cevap alanlarını eksiksiz doldurun.');
      return;
    }

    if (
      form.cevapTarihi > this.bugununTarihi() ||
      (kayit.raporTarihi && form.cevapTarihi < kayit.raporTarihi)
    ) {
      this.hataGoster('Cevap tarihi geçerli tarih aralığında olmalıdır.');
      return;
    }

    this.confirmationService.confirm({
      header: 'Cevap Kaydı Onayı',
      message: `${kayit.raporKayitNo} numaralı rapora cevap kaydı oluşturulsun mu?`,
      acceptLabel: 'Evet',
      rejectLabel: 'Hayır',

      accept: () => {
        this.yukleniyor = true;

        this.api
          .cevapKaydet(kayit.id, {
            ...form,
            cevapNumarasi: form.cevapNumarasi.trim(),
            sonuc: form.sonuc.trim(),
          })
          .subscribe({
            next: () => {
              this.yukleniyor = false;
              this.cevapDialogAcik = false;
              this.cevapRapor = null;

              this.basariGoster('Cevap kaydı başarıyla oluşturuldu.');
              this.sorgula(this.page);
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

  tahakkukKes(): void {
    if (!this.tahakkukaUygun || !this.seciliKayit || this.yukleniyor) {
      return;
    }

    const { id, raporKayitNo } = this.seciliKayit;

    this.confirmationService.confirm({
      header: 'Tahakkuk Kes Onayı',
      message: `${raporKayitNo} numaralı rapor için tahakkuk kesilsin mi?`,
      acceptLabel: 'Evet',
      rejectLabel: 'Hayır',

      accept: () => {
        if (this.yukleniyor) return;

        this.yukleniyor = true;

        this.api.tahakkukKes(id).subscribe({
          next: (sonuc) => {
            this.yukleniyor = false;

            this.basariGoster(`Tahakkuk başarıyla kesildi. Fiş No: ${sonuc.tahakkukFisNo}`);

            this.sorgula(this.page);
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

  iptalOnayi(): void {
    if (!this.iptaleUygun || this.yukleniyor) return;

    this.iptalDialogAcik = true;
  }

  iptalKaydet(): void {
    if (!this.iptaleUygun || !this.seciliKayit || this.yukleniyor) {
      return;
    }

    const kayit = this.seciliKayit;

    this.confirmationService.confirm({
      header: 'İptal Onayı',
      message: `${kayit.raporKayitNo} numaralı rapor iptal edilsin mi?`,
      acceptLabel: 'Evet',
      rejectLabel: 'Hayır',
      accept: () => {
        this.yukleniyor = true;

        this.api.iptalEt(kayit.id).subscribe({
          next: () => {
            this.yukleniyor = false;
            this.iptalDialogAcik = false;

            this.basariGoster('Rapor kaydı başarıyla iptal edildi.');
            this.sorgula(this.page);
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

    const mesaj = error.error?.mesaj || error.error?.detail || error.error?.message;

    if (error.status === 0) {
      this.hataGoster('İstek engellendi veya sunucuya ulaşılamadı. Console bölümünü kontrol edin.');
      return;
    }

    this.hataGoster(mesaj || `İşlem başarısız. HTTP hata kodu: ${error.status}`);
  }

  private tarihGecerliMi(tarih: string): boolean {
    const eslesme = /^(\d{4})-(\d{2})-(\d{2})$/.exec(tarih);
    if (!eslesme) return false;

    const yil = Number(eslesme[1]);
    const ay = Number(eslesme[2]);
    const gun = Number(eslesme[3]);
    const kontrol = new Date(yil, ay - 1, gun);

    return (
      kontrol.getFullYear() === yil && kontrol.getMonth() === ay - 1 && kontrol.getDate() === gun
    );
  }

  private bugununTarihi(): string {
    const date = new Date();
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
  }
}
