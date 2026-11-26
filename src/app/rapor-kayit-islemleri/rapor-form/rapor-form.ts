import { ChangeDetectorRef, Component, DestroyRef, Input, OnInit, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { forkJoin, merge, of, debounceTime, map, switchMap, catchError, tap } from 'rxjs';
import { SelectModule } from 'primeng/select';
import { DatePickerModule } from 'primeng/datepicker';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { MessageService } from 'primeng/api';
import {
  KimlikBilgisi,
  RaporGuncelleme,
  RaporKaydi,
  RaporKayitApiService,
  Referans,
  YeniRapor,
} from '../../rapor-kayit-api.service';
import {
  alanHatasi,
  bugununTarihi,
  apiHataMesaji,
  islemHatasi,
  tarihGecerliMi,
  tcknDogrula,
} from '../../shared/rapor-yardimcilari';

type AlanAdi =
  | 'vergiKimlikNo'
  | 'tcKimlikNo'
  | 'unvan'
  | 'vergiKoduId'
  | 'anaRaporTuruId'
  | 'raporTuruId'
  | 'duzenlemeTarihi'
  | 'raporTarihi'
  | 'raporNumarasi'
  | 'aciklama';
type AlanTuru = 'metin' | 'secim' | 'tarih' | 'aciklama';
interface AlanTanim {
  ad: AlanAdi;
  etiket: string;
  tur: AlanTuru;
  uzunluk?: number;
  zorunlu?: boolean;
  genis?: boolean;
}

@Component({
  selector: 'app-rapor-form',
  standalone: true,
  imports: [ReactiveFormsModule, SelectModule, DatePickerModule, InputTextModule, TextareaModule],
  templateUrl: './rapor-form.html',
})
export class RaporFormComponent implements OnInit {
  @Input() kayit: RaporKaydi | null = null;

  private readonly fb = inject(FormBuilder);
  private readonly api = inject(RaporKayitApiService);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly destroyRef = inject(DestroyRef);

  readonly form = this.fb.nonNullable.group({
    vergiKimlikNo: ['', Validators.pattern(/^\d{10}$/)],
    tcKimlikNo: ['', tcknDogrula],
    unvan: ['', [Validators.required, Validators.maxLength(120)]],
    vergiKoduId: ['', Validators.required],
    anaRaporTuruId: ['', Validators.required],
    raporTuruId: ['', Validators.required],
    duzenlemeTarihi: ['', Validators.required],
    raporTarihi: ['', Validators.required],
    raporNumarasi: ['', [Validators.required, Validators.maxLength(50)]],
    aciklama: ['', Validators.maxLength(255)],
  });

  readonly alanlar: AlanTanim[] = [
    { ad: 'vergiKimlikNo', etiket: 'Vergi Kimlik No', tur: 'metin', uzunluk: 10 },
    { ad: 'tcKimlikNo', etiket: 'T.C. Kimlik No', tur: 'metin', uzunluk: 11 },
    {
      ad: 'unvan',
      etiket: 'Ad Soyad / Ünvan',
      tur: 'metin',
      uzunluk: 120,
      zorunlu: true,
      genis: true,
    },
    { ad: 'vergiKoduId', etiket: 'Vergi Kodu', tur: 'secim', zorunlu: true },
    { ad: 'anaRaporTuruId', etiket: 'Ana Rapor Türü', tur: 'secim', zorunlu: true },
    { ad: 'raporTuruId', etiket: 'Rapor Türü', tur: 'secim', zorunlu: true },
    { ad: 'duzenlemeTarihi', etiket: 'Düzenleme Tarihi', tur: 'tarih', zorunlu: true },
    { ad: 'raporTarihi', etiket: 'Rapor Tarihi', tur: 'tarih', zorunlu: true },
    { ad: 'raporNumarasi', etiket: 'Rapor Numarası', tur: 'metin', uzunluk: 50, zorunlu: true },
    { ad: 'aciklama', etiket: 'Açıklama', tur: 'aciklama', uzunluk: 255, genis: true },
  ];

  readonly bugun = new Date();
  anaTurler: Referans[] = [];
  raporTurleri: Referans[] = [];
  vergiKodlari: Array<Referans & { etiket: string }> = [];
  hazir = false;
  kimlikDogrulandi = false;
  kimlikHatasi = '';
  kimlikAlan: 'vergiKimlikNo' | 'tcKimlikNo' = 'vergiKimlikNo';

  ngOnInit(): void {
    this.form.controls.raporTuruId.disable({ emitEvent: false });
    this.form.controls.anaRaporTuruId.valueChanges
      .pipe(
        tap(() => {
          this.raporTurleri = [];
          this.form.controls.raporTuruId.reset('', { emitEvent: false });
          this.form.controls.raporTuruId.disable({ emitEvent: false });
        }),
        switchMap((id) => (id ? this.api.raporTurleri(id) : of([] as Referans[]))),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (turler) => {
          this.raporTurleri = turler;
          if (this.form.controls.anaRaporTuruId.value) {
            this.form.controls.raporTuruId.enable({ emitEvent: false });
          }
          this.cdr.markForCheck();
        },
        error: (e: HttpErrorResponse) => islemHatasi(this.messages, e),
      });

    merge(
      this.form.controls.vergiKimlikNo.valueChanges.pipe(
        map((numara) => ({ alan: 'vergiKimlikNo' as const, numara })),
      ),
      this.form.controls.tcKimlikNo.valueChanges.pipe(
        map((numara) => ({ alan: 'tcKimlikNo' as const, numara })),
      ),
    )
      .pipe(
        tap(({ alan }) => {
          this.kimlikDogrulandi = false;
          this.kimlikHatasi = '';
          this.kimlikAlan = alan;
          this.form.controls.unvan.setValue('', { emitEvent: false });
          const diger = alan === 'tcKimlikNo' ? 'vergiKimlikNo' : 'tcKimlikNo';
          this.form.controls[diger].setValue('', { emitEvent: false });
          this.cdr.markForCheck();
        }),
        debounceTime(400),
        switchMap(({ alan, numara }) => {
          const gecerli =
            alan === 'vergiKimlikNo'
              ? /^\d{10}$/.test(numara)
              : this.form.controls.tcKimlikNo.valid;
          if (!gecerli) return of({ kimlik: null as KimlikBilgisi | null, hata: '' });
          const kriter =
            alan === 'vergiKimlikNo' ? { vergiKimlikNo: numara } : { tcKimlikNo: numara };
          return this.api.kimlikBul(kriter).pipe(
            map((kimlik) => ({ kimlik: kimlik as KimlikBilgisi | null, hata: '' })),
            catchError((e: HttpErrorResponse) =>
              of({
                kimlik: null as KimlikBilgisi | null,
                hata:
                  e.status === 404
                    ? 'Kimlik kaydı bulunamadı. Yeni kişi eklenemez.'
                    : apiHataMesaji(e),
              }),
            ),
          );
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(({ kimlik, hata }) => {
        this.kimlikBilgisiniDoldur(kimlik);
        this.kimlikHatasi = this.kimlikDogrulandi ? '' : hata;
        this.cdr.markForCheck();
      });

    forkJoin({ ana: this.api.anaTurler(), vergi: this.api.vergiKodlari() })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: ({ ana, vergi }) => {
          this.anaTurler = ana;
          this.vergiKodlari = vergi.map((k) => ({ ...k, etiket: `${k.kod} - ${k.ad}` }));
          if (this.kayit) this.mevcutKaydiYukle(this.kayit);
          else {
            this.form.reset({ duzenlemeTarihi: bugununTarihi() }, { emitEvent: false });
            this.hazir = true;
          }
          this.cdr.markForCheck();
        },
        error: (e: HttpErrorResponse) => islemHatasi(this.messages, e),
      });
  }

  private mevcutKaydiYukle(kayit: RaporKaydi): void {
    const ana = this.anaTurler.find((t) => t.ad === kayit.anaRaporTuruAdi);
    const vergi = this.vergiKodlari.find((v) => v.kod === kayit.vergiKodu);
    if (!ana || !vergi) {
      this.messages.add({
        severity: 'error',
        summary: 'Hata',
        detail: 'Rapor türü veya vergi kodu eşleştirilemedi.',
      });
      return;
    }
    this.api
      .raporTurleri(ana.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (turler) => {
          const tur = turler.find((t) => t.ad === kayit.raporTuruAdi);
          if (!tur) {
            this.messages.add({
              severity: 'error',
              summary: 'Hata',
              detail: 'Rapor türü bulunamadı.',
            });
            return;
          }
          this.raporTurleri = turler;
          this.form.reset(
            {
              vergiKimlikNo: kayit.vergiKimlikNo ?? '',
              tcKimlikNo: kayit.tcKimlikNo ?? '',
              unvan: kayit.unvan ?? '',
              vergiKoduId: vergi.id,
              anaRaporTuruId: ana.id,
              raporTuruId: tur.id,
              duzenlemeTarihi: kayit.duzenlemeTarihi ?? '',
              raporTarihi: kayit.raporTarihi ?? '',
              raporNumarasi: kayit.raporNumarasi ?? '',
              aciklama: kayit.aciklama ?? '',
            },
            { emitEvent: false },
          );
          this.form.controls.raporTuruId.enable({ emitEvent: false });
          this.hazir = true;
          this.kimlikAlan = kayit.tcKimlikNo ? 'tcKimlikNo' : 'vergiKimlikNo';
          const kriter = kayit.tcKimlikNo
            ? { tcKimlikNo: kayit.tcKimlikNo }
            : { vergiKimlikNo: kayit.vergiKimlikNo ?? '' };
          const arananAlan = kayit.tcKimlikNo ? 'tcKimlikNo' : 'vergiKimlikNo';
          const arananNumara = kayit.tcKimlikNo ?? kayit.vergiKimlikNo ?? '';
          this.api
            .kimlikBul(kriter)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe({
              next: (kimlik) => {
                // Kullanıcı numarayı değiştirdiyse eski sorgu sonucu formu ezmesin.
                if (this.form.controls[arananAlan].value !== arananNumara) return;
                this.kimlikBilgisiniDoldur(kimlik);
                this.kimlikHatasi = this.kimlikDogrulandi
                  ? ''
                  : 'Kimlik tablosunda geçerli bir VKN bulunamadı.';
                this.cdr.markForCheck();
              },
              error: () => {
                if (this.form.controls[arananAlan].value !== arananNumara) return;
                this.kimlikDogrulandi = false;
                this.kimlikHatasi = 'Kimlik tablosundan doğrulama yapılamadı.';
                this.cdr.markForCheck();
              },
            });
          this.cdr.markForCheck();
        },
        error: (e: HttpErrorResponse) => islemHatasi(this.messages, e),
      });
  }

  private kimlikBilgisiniDoldur(kimlik: KimlikBilgisi | null): void {
    this.kimlikDogrulandi = !!kimlik?.vergiKimlikNo && !!kimlik?.unvan;
    if (!this.kimlikDogrulandi || !kimlik) return;
    this.form.patchValue(
      {
        vergiKimlikNo: kimlik.vergiKimlikNo ?? '',
        tcKimlikNo: kimlik.tcKimlikNo ?? '',
        unvan: kimlik.unvan,
      },
      { emitEvent: false },
    );
  }

  hata(alan: AlanAdi): string {
    const formKontrol = this.form.controls[alan];
    const normalHata = alanHatasi(
      formKontrol,
      `${this.alanlar.find((a) => a.ad === alan)?.etiket} zorunludur.`,
    );
    return normalHata || (this.kimlikAlan === alan ? this.kimlikHatasi : '');
  }

  dogrula(): boolean {
    this.form.markAllAsTouched();
    const form = this.form.getRawValue();
    if (!this.kimlikDogrulandi || !form.vergiKimlikNo) {
      this.kimlikAlan = form.tcKimlikNo ? 'tcKimlikNo' : 'vergiKimlikNo';
      this.kimlikHatasi ||= 'Kimlik tablosundan doğrulanan VKN ve ünvan bilgileri gereklidir.';
    }
    for (const alan of ['duzenlemeTarihi', 'raporTarihi'] as const) {
      const deger = form[alan];
      if (!deger) continue;
      if (!tarihGecerliMi(deger)) this.form.controls[alan].setErrors({ gecersizTarih: true });
      else if (deger > bugununTarihi()) this.form.controls[alan].setErrors({ gelecekTarih: true });
    }
    if (form.raporTarihi && form.duzenlemeTarihi && form.raporTarihi > form.duzenlemeTarihi) {
      this.form.controls.raporTarihi.setErrors({ tarihAraligi: true });
    }
    this.cdr.markForCheck();
    return this.hazir && this.kimlikDogrulandi && this.form.valid;
  }

  deger(): YeniRapor {
    const deger = this.form.getRawValue();
    return {
      ...deger,
      vergiKimlikNo: deger.vergiKimlikNo || null,
      tcKimlikNo: deger.tcKimlikNo || null,
      raporTarihi: deger.raporTarihi || null,
      raporNumarasi: deger.raporNumarasi || null,
      aciklama: deger.aciklama || null,
    };
  }

  guncellemeDegeri(): RaporGuncelleme {
    const deger = this.form.getRawValue();
    return {
      ...deger,
      vergiKimlikNo: deger.vergiKimlikNo || null,
      tcKimlikNo: deger.tcKimlikNo || null,
      aciklama: deger.aciklama || null,
    };
  }

  sunucuHatasi(e: HttpErrorResponse): void {
    islemHatasi(this.messages, e, this.form);
    this.cdr.markForCheck();
  }
}
