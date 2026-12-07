import { TranslatePipe, TranslateService } from '@ngx-translate/core';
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
  vknDogrula,
  tarihDogrula,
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
  imports: [
    TranslatePipe,
    ReactiveFormsModule,
    SelectModule,
    DatePickerModule,
    InputTextModule,
    TextareaModule,
  ],
  templateUrl: './rapor-form.html',
})
export class RaporFormComponent implements OnInit {
  @Input() kayit: RaporKaydi | null = null;

  private readonly translate = inject(TranslateService);
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(RaporKayitApiService);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly destroyRef = inject(DestroyRef);

  readonly form = this.fb.nonNullable.group({
    vergiKimlikNo: ['', vknDogrula],
    tcKimlikNo: ['', tcknDogrula],
    unvan: ['', [Validators.required, Validators.maxLength(120), Validators.pattern(/\S/)]],
    vergiKoduId: ['', Validators.required],
    anaRaporTuruId: ['', Validators.required],
    raporTuruId: ['', Validators.required],
    duzenlemeTarihi: ['', [Validators.required, tarihDogrula]],
    raporTarihi: ['', [Validators.required, tarihDogrula]],
    raporNumarasi: ['', [Validators.required, Validators.maxLength(50), Validators.pattern(/\S/)]],
    aciklama: ['', Validators.maxLength(255)],
  });

  readonly alanlar: AlanTanim[] = [
    { ad: 'vergiKimlikNo', etiket: 'field.vergiKimlikNo', tur: 'metin', uzunluk: 10 },
    { ad: 'tcKimlikNo', etiket: 'field.tcKimlikNo', tur: 'metin', uzunluk: 11 },
    { ad: 'unvan', etiket: 'field.unvan', tur: 'metin', uzunluk: 120, zorunlu: true, genis: true },
    { ad: 'vergiKoduId', etiket: 'field.vergiKoduId', tur: 'secim', zorunlu: true },
    { ad: 'anaRaporTuruId', etiket: 'field.anaRaporTuruId', tur: 'secim', zorunlu: true },
    { ad: 'raporTuruId', etiket: 'field.raporTuruId', tur: 'secim', zorunlu: true },
    { ad: 'duzenlemeTarihi', etiket: 'field.duzenlemeTarihi', tur: 'tarih', zorunlu: true },
    { ad: 'raporTarihi', etiket: 'field.raporTarihi', tur: 'tarih', zorunlu: true },
    {
      ad: 'raporNumarasi',
      etiket: 'field.raporNumarasi',
      tur: 'metin',
      uzunluk: 50,
      zorunlu: true,
    },
    { ad: 'aciklama', etiket: 'field.aciklama', tur: 'aciklama', uzunluk: 255, genis: true },
  ];

  readonly bugun = new Date();
  anaTurler: Referans[] = [];
  raporTurleri: Referans[] = [];
  vergiKodlari: Array<Referans & { etiket: string }> = [];
  hazir = false;
  kimlikDogrulandi = false;
  kimlikHatasi = '';
  kimlikAlan: 'vergiKimlikNo' | 'tcKimlikNo' = 'vergiKimlikNo';
  yuklemeHatasi = false;

  ngOnInit(): void {
    merge(
      this.form.controls.duzenlemeTarihi.valueChanges,
      this.form.controls.raporTarihi.valueChanges,
    )
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        const raporTarihi = this.form.controls.raporTarihi;
        if (raporTarihi.hasError('tarihAraligi')) {
          const hatalar = { ...raporTarihi.errors };
          delete hatalar['tarihAraligi'];
          raporTarihi.setErrors(Object.keys(hatalar).length ? hatalar : null, { emitEvent: false });
        }
        this.cdr.markForCheck();
      });
    this.form.controls.raporTuruId.disable({ emitEvent: false });
    this.form.controls.anaRaporTuruId.valueChanges
      .pipe(
        tap(() => {
          this.raporTurleri = [];
          this.form.controls.raporTuruId.reset('', { emitEvent: false });
          this.form.controls.raporTuruId.disable({ emitEvent: false });
        }),
        switchMap((id) =>
          id
            ? this.api.raporTurleri(id).pipe(
                catchError((e: HttpErrorResponse) => {
                  islemHatasi(this.messages, e, this.translate);
                  return of([] as Referans[]);
                }),
              )
            : of([] as Referans[]),
        ),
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
        error: (e: HttpErrorResponse) => islemHatasi(this.messages, e, this.translate),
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
          const kontrol = this.form.controls[alan];
          // İki kimlik alanı da tek başına opsiyoneldir. Boş/eksik/hatalı değer aratılmaz.
          if (!numara || kontrol.invalid) {
            return of({
              alan,
              numara,
              arandi: false,
              kimlik: null as KimlikBilgisi | null,
              hata: '',
            });
          }
          const kriter =
            alan === 'vergiKimlikNo' ? { vergiKimlikNo: numara } : { tcKimlikNo: numara };
          return this.api.kimlikBul(kriter).pipe(
            map((kimlik) => ({
              alan,
              numara,
              arandi: true,
              kimlik: kimlik as KimlikBilgisi | null,
              hata: '',
            })),
            catchError((e: HttpErrorResponse) =>
              of({
                alan,
                numara,
                arandi: true,
                kimlik: null as KimlikBilgisi | null,
                hata:
                  e.status === 404
                    ? alan === 'tcKimlikNo'
                      ? 'notice.identityMissingByTckn'
                      : 'notice.identityMissingByVkn'
                    : apiHataMesaji(e, this.translate),
              }),
            ),
          );
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(({ alan, numara, arandi, kimlik, hata }) => {
        if (this.kimlikAlan !== alan || this.form.controls[alan].value !== numara) return;
        if (!arandi) {
          this.kimlikHatasi = '';
        } else {
          this.kimlikBilgisiniDoldur(kimlik, alan, numara);
          this.kimlikHatasi = this.kimlikDogrulandi
            ? ''
            : hata ||
              this.kimlikHatasi ||
              (alan === 'tcKimlikNo'
                ? 'notice.identityTcknRequiresVkn'
                : 'notice.identityInvalidTin');
        }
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
        error: (e: HttpErrorResponse) => {
          this.yuklemeHatasi = true;
          islemHatasi(this.messages, e, this.translate);
          this.cdr.markForCheck();
        },
      });
  }

  private mevcutKaydiYukle(kayit: RaporKaydi): void {
    const ana = this.anaTurler.find((t) => t.ad === kayit.anaRaporTuruAdi);
    const vergi = this.vergiKodlari.find((v) => v.kod === kayit.vergiKodu);
    if (!ana || !vergi) {
      this.yuklemeHatasi = true;
      this.messages.add({
        severity: 'error',
        summary: this.translate.instant('common.error'),
        detail: this.translate.instant('notice.invalidReference'),
      });
      this.cdr.markForCheck();
      return;
    }
    this.api
      .raporTurleri(ana.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (turler) => {
          const tur = turler.find((t) => t.ad === kayit.raporTuruAdi);
          if (!tur) {
            this.yuklemeHatasi = true;
            this.messages.add({
              severity: 'error',
              summary: this.translate.instant('common.error'),
              detail: this.translate.instant('notice.missingReportType'),
            });
            this.cdr.markForCheck();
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
                if (this.form.controls[arananAlan].value !== arananNumara) return;
                this.kimlikBilgisiniDoldur(kimlik, arananAlan, arananNumara);
                this.kimlikHatasi = this.kimlikDogrulandi
                  ? ''
                  : this.kimlikHatasi ||
                    (arananAlan === 'tcKimlikNo'
                      ? 'notice.identityTcknRequiresVkn'
                      : 'notice.identityInvalidTin');
                this.cdr.markForCheck();
              },
              error: (e: HttpErrorResponse) => {
                if (this.form.controls[arananAlan].value !== arananNumara) return;
                this.kimlikDogrulandi = false;
                this.kimlikHatasi =
                  e.status === 404
                    ? arananAlan === 'tcKimlikNo'
                      ? 'notice.identityMissingByTckn'
                      : 'notice.identityMissingByVkn'
                    : apiHataMesaji(e, this.translate);
                this.cdr.markForCheck();
              },
            });
          this.cdr.markForCheck();
        },
        error: (e: HttpErrorResponse) => {
          this.yuklemeHatasi = true;
          islemHatasi(this.messages, e, this.translate);
          this.cdr.markForCheck();
        },
      });
  }

  private kimlikBilgisiniDoldur(
    kimlik: KimlikBilgisi | null,
    arananAlan: 'vergiKimlikNo' | 'tcKimlikNo',
    arananNumara: string,
  ): void {
    this.kimlikDogrulandi = false;
    if (!kimlik) return;
    if (!kimlik.vergiKimlikNo || !/^\d{10}$/.test(kimlik.vergiKimlikNo)) {
      this.kimlikHatasi = 'notice.identityInvalidTin';
      return;
    }
    if (!kimlik.unvan || !/\S/.test(kimlik.unvan)) {
      this.kimlikHatasi = 'notice.identityInvalidName';
      return;
    }
    if (kimlik[arananAlan] !== arananNumara) {
      this.kimlikHatasi =
        arananAlan === 'tcKimlikNo'
          ? 'notice.identityMismatchByTckn'
          : 'notice.identityMismatchByVkn';
      return;
    }
    this.form.patchValue(
      {
        vergiKimlikNo: kimlik.vergiKimlikNo,
        tcKimlikNo: kimlik.tcKimlikNo ?? '',
        unvan: kimlik.unvan,
      },
      { emitEvent: false },
    );
    this.kimlikDogrulandi = true;
    this.kimlikHatasi = '';
  }

  hata(alan: AlanAdi): string {
    const formKontrol = this.form.controls[alan];
    if (
      alan === 'raporTuruId' &&
      formKontrol.touched &&
      !formKontrol.value &&
      this.form.controls.anaRaporTuruId.value
    ) {
      return this.translate.instant('validation.reportTypeRequired');
    }
    const normalHata = alanHatasi(formKontrol, `field.${alan}`, this.translate);
    return (
      normalHata ||
      (this.kimlikAlan === alan
        ? this.kimlikHatasi.startsWith('notice.')
          ? this.translate.instant(this.kimlikHatasi)
          : this.kimlikHatasi
        : '')
    );
  }

  dogrula(): boolean {
    this.form.markAllAsTouched();
    const form = this.form.getRawValue();
    if (!this.kimlikDogrulandi || !form.vergiKimlikNo) {
      this.kimlikAlan = form.tcKimlikNo ? 'tcKimlikNo' : 'vergiKimlikNo';
      this.kimlikHatasi ||=
        !form.tcKimlikNo && !form.vergiKimlikNo
          ? 'notice.identityNumberRequired'
          : form.tcKimlikNo
            ? 'notice.identityTcknRequiresVkn'
            : 'notice.identityRequired';
    }
    for (const alan of ['duzenlemeTarihi', 'raporTarihi'] as const) {
      const deger = form[alan];
      if (!deger) continue;
      if (!tarihGecerliMi(deger))
        this.form.controls[alan].setErrors({
          ...this.form.controls[alan].errors,
          gecersizTarih: true,
        });
      else if (deger > bugununTarihi())
        this.form.controls[alan].setErrors({
          ...this.form.controls[alan].errors,
          gelecekTarih: true,
        });
    }
    if (form.raporTarihi && form.duzenlemeTarihi && form.raporTarihi > form.duzenlemeTarihi) {
      this.form.controls.raporTarihi.setErrors({
        ...this.form.controls.raporTarihi.errors,
        tarihAraligi: true,
      });
    }
    this.cdr.markForCheck();
    const raporTuruSecili = !!form.raporTuruId && this.form.controls.raporTuruId.enabled;
    return (
      this.hazir &&
      !this.yuklemeHatasi &&
      this.kimlikDogrulandi &&
      raporTuruSecili &&
      this.form.valid
    );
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
    islemHatasi(this.messages, e, this.translate, this.form);
    this.cdr.markForCheck();
  }
}
