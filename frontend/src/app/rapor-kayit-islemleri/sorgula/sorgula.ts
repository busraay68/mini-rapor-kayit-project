import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { ChangeDetectorRef, Component, DestroyRef, OnInit, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';
import { TableModule } from 'primeng/table';
import { MultiSelectModule } from 'primeng/multiselect';
import { SelectModule } from 'primeng/select';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TagModule } from 'primeng/tag';
import { DatePickerModule } from 'primeng/datepicker';
import { catchError, merge, of, switchMap, tap } from 'rxjs';
import {
  Durum,
  RaporKaydi,
  RaporKayitApiService,
  Referans,
  Sayfa,
} from '../../rapor-kayit-api.service';
import {
  DURUMLAR,
  alanHatasi,
  basariMesaji,
  bugununTarihi,
  islemHatasi,
  tarihDogrula,
  tcknDogrula,
  vknDogrula,
} from '../../shared/rapor-yardimcilari';
import {
  RaporIslem,
  RaporIslemButonlariComponent,
} from '../rapor-islem-butonlari/rapor-islem-butonlari';

type MetinFiltreAdi = 'raporKayitNo' | 'vergiKimlikNo' | 'tcKimlikNo';
type Sutun =
  | 'sec'
  | 'raporKayitNo'
  | 'vergiKimlikNo'
  | 'tcKimlikNo'
  | 'unvan'
  | 'duzenlemeTarihi'
  | 'vergiKodu'
  | 'vergiAdi'
  | 'anaRaporTuruAdi'
  | 'raporTuruAdi'
  | 'tahakkukFisNo'
  | 'durum';

@Component({
  selector: 'app-sorgula',
  standalone: true,
  imports: [
    TranslatePipe,
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    TableModule,
    MultiSelectModule,
    SelectModule,
    ButtonModule,
    InputTextModule,
    TagModule,
    DatePickerModule,
    RaporIslemButonlariComponent,
  ],
  templateUrl: './sorgula.html',
})
export class SorgulaComponent implements OnInit {
  readonly translate = inject(TranslateService);
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(RaporKayitApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly confirm = inject(ConfirmationService);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly destroyRef = inject(DestroyRef);

  readonly queryForm = this.fb.nonNullable.group({
    raporKayitNo: ['', Validators.maxLength(32)],
    vergiKimlikNo: ['', vknDogrula],
    tcKimlikNo: ['', tcknDogrula],
    baslangicTarihi: ['', tarihDogrula],
    bitisTarihi: ['', tarihDogrula],
    anaRaporTuruId: [''],
    raporTuruId: [''],
    durum: [''],
  });
  readonly metinFiltreleri: { ad: MetinFiltreAdi; etiket: string; uzunluk: number }[] = [
    { ad: 'raporKayitNo', etiket: 'field.raporKayitNo', uzunluk: 32 },
    { ad: 'vergiKimlikNo', etiket: 'field.vergiKimlikNo', uzunluk: 10 },
    { ad: 'tcKimlikNo', etiket: 'field.tcKimlikNo', uzunluk: 11 },
  ];
  readonly durumSecenekleri = computed(() => {
    this.translate.currentLang();
    return DURUMLAR.map((value) => ({ value, label: this.translate.instant(`durum.${value}`) }));
  });
  readonly sutunSecenekleri = computed(() => {
    this.translate.currentLang();
    return this.sutunlar
      .slice(1)
      .map((value) => ({ value, label: this.translate.instant(`field.${value}`) }));
  });
  readonly sutunlar: Sutun[] = [
    'sec',
    'raporKayitNo',
    'vergiKimlikNo',
    'tcKimlikNo',
    'unvan',
    'duzenlemeTarihi',
    'vergiKodu',
    'vergiAdi',
    'anaRaporTuruAdi',
    'raporTuruAdi',
    'tahakkukFisNo',
    'durum',
  ];

  readonly sutunGenislikleri: Record<Sutun, string> = {
    sec: '4.5rem',
    raporKayitNo: '12rem',
    vergiKimlikNo: '14rem',
    tcKimlikNo: '15rem',
    unvan: '18rem',
    duzenlemeTarihi: '12rem',
    vergiKodu: '10rem',
    vergiAdi: '15rem',
    anaRaporTuruAdi: '16rem',
    raporTuruAdi: '15rem',
    tahakkukFisNo: '17rem',
    durum: '16rem',
  };

  anaTurListesi: Referans[] = [];
  raporTurleri: Referans[] = [];
  sonuc: Sayfa<RaporKaydi> | null = null;
  seciliKayit: RaporKaydi | null = null;
  gorunenSutunlar = new Set(this.sutunlar);
  secilenSutunlar = this.sutunlar.slice(1);
  sayfa = 0;
  sayfaBoyutu = 10;
  readonly sayfaBoyutlari = [10, 25, 50, 100];
  yukleniyor = false;
  sorgulandi = false;
  sorguHatasi = false;
  tarihHatasi = '';
  readonly bugun = bugununTarihi();
  readonly bugunDate = new Date();

  ngOnInit(): void {
    merge(
      this.queryForm.controls.baslangicTarihi.valueChanges,
      this.queryForm.controls.bitisTarihi.valueChanges,
    )
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.tarihHatasi = '';
        this.cdr.markForCheck();
      });
    this.queryForm.controls.raporTuruId.disable({ emitEvent: false });
    this.queryForm.controls.anaRaporTuruId.valueChanges
      .pipe(
        tap(() => {
          this.raporTurleri = [];
          this.queryForm.controls.raporTuruId.reset('', { emitEvent: false });
          this.queryForm.controls.raporTuruId.disable({ emitEvent: false });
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
          if (this.queryForm.controls.anaRaporTuruId.value) {
            this.queryForm.controls.raporTuruId.enable({ emitEvent: false });
          }
          this.cdr.markForCheck();
        },
        error: (e: HttpErrorResponse) => islemHatasi(this.messages, e, this.translate),
      });

    this.api.anaTurler().subscribe({
      next: (turler) => {
        this.anaTurListesi = turler;
        this.cdr.markForCheck();
      },
      error: (e: HttpErrorResponse) => islemHatasi(this.messages, e, this.translate),
    });
    const raporKayitNo = this.route.snapshot.queryParamMap.get('raporKayitNo');
    if (raporKayitNo) {
      this.queryForm.controls.raporKayitNo.setValue(raporKayitNo);
      this.sorgula();
    }
  }

  alanHatasi(ad: MetinFiltreAdi): string {
    return alanHatasi(this.queryForm.controls[ad], `field.${ad}`, this.translate);
  }

  secimHatasi(ad: 'anaRaporTuruId' | 'raporTuruId' | 'durum'): string {
    return alanHatasi(this.queryForm.controls[ad], `field.${ad}`, this.translate);
  }

  tarihAlanHatasi(ad: 'baslangicTarihi' | 'bitisTarihi'): string {
    return alanHatasi(this.queryForm.controls[ad], `field.${ad}`, this.translate);
  }

  sorgula(sayfa = 0): void {
    this.queryForm.markAllAsTouched();
    this.tarihHatasi = '';
    if (this.queryForm.invalid) return;
    const deger = this.queryForm.getRawValue();
    if (deger.baslangicTarihi && deger.bitisTarihi && deger.baslangicTarihi > deger.bitisTarihi) {
      this.tarihHatasi = 'validation.dateOrder';
      return;
    }

    this.seciliKayit = null;
    this.sorgulandi = true;
    this.sorguHatasi = false;
    this.yukleniyor = true;
    this.sonuc = null;
    this.api
      .sorgula(
        {
          raporKayitNo: deger.raporKayitNo,
          vergiKimlikNo: deger.vergiKimlikNo,
          tcKimlikNo: deger.tcKimlikNo,
          anaRaporTuruId: deger.anaRaporTuruId,
          raporTuruId: deger.raporTuruId,
          duzenlemeTarihiBaslangic: deger.baslangicTarihi,
          duzenlemeTarihiBitis: deger.bitisTarihi,
          durum: deger.durum as Durum | '',
        },
        sayfa,
        this.sayfaBoyutu,
      )
      .subscribe({
        next: (cevap) => {
          const veri = cevap as Sayfa<RaporKaydi> & {
            page?: Pick<Sayfa<RaporKaydi>, 'number' | 'size' | 'totalPages' | 'totalElements'>;
          };
          this.sonuc = {
            content: veri.content ?? [],
            number: veri.number ?? veri.page?.number ?? sayfa,
            size: veri.size ?? veri.page?.size ?? this.sayfaBoyutu,
            totalElements: veri.totalElements ?? veri.page?.totalElements ?? 0,
            totalPages: veri.totalPages ?? veri.page?.totalPages ?? 0,
          };
          this.sayfa = this.sonuc.number;
          this.yukleniyor = false;
          this.cdr.markForCheck();
        },
        error: (e: HttpErrorResponse) => {
          this.yukleniyor = false;
          this.sorguHatasi = true;
          islemHatasi(this.messages, e, this.translate, this.queryForm);
          this.cdr.markForCheck();
        },
      });
  }

  temizle(): void {
    this.queryForm.reset();
    this.queryForm.controls.raporTuruId.disable({ emitEvent: false });
    this.tarihHatasi = '';
    this.seciliKayit = null;
    this.sonuc = null;
    this.sorgulandi = false;
    this.sorguHatasi = false;
  }

  boyutDegistir(deger: number): void {
    this.sayfaBoyutu = Number(deger);
    this.sorgula();
  }
  sutunDegistir(liste: Sutun[]): void {
    this.gorunenSutunlar = new Set(['sec', ...liste]);
  }
  hucreDegeri(kayit: RaporKaydi, sutun: Sutun): string {
    return sutun !== 'sec' && sutun !== 'durum' && sutun !== 'duzenlemeTarihi'
      ? String(kayit[sutun] ?? '—')
      : '—';
  }
  durumYaz(kayit: RaporKaydi): string {
    return this.translate.instant(`durum.${kayit.durum}`);
  }
  durumRengi(kayit: RaporKaydi): 'info' | 'success' | 'danger' | 'warn' {
    switch (kayit.durum) {
      case 'KAYITLI':
        return 'info';
      case 'CEVAPLANDI':
        return 'success';
      case 'IPTAL':
        return 'danger';
      case 'TAHAKKUK_KESILDI':
        return 'warn';
    }
  }

  islemYap(islem: RaporIslem): void {
    const kayit = this.seciliKayit;
    const id = kayit?.id;
    switch (islem) {
      case 'ekle':
        void this.router.navigate(['/rapor-kayit-islemleri/ekle']);
        return;
      case 'guncelle':
        if (id) void this.router.navigate(['/rapor-kayit-islemleri/guncelle', id]);
        return;
      case 'goruntule':
        if (id) void this.router.navigate(['/rapor-kayit-islemleri/goruntule', id]);
        return;
      case 'cevap':
        if (id) void this.router.navigate(['/rapor-kayit-islemleri/cevap', id]);
        return;
      case 'iptal':
        if (kayit?.durum === 'KAYITLI') this.iptalEt(kayit);
        return;
      case 'tahakkuk':
        if (kayit?.durum === 'KAYITLI' && !kayit.tahakkukFisNo) this.tahakkukKes(kayit);
        return;
    }
  }

  private iptalEt(kayit: RaporKaydi): void {
    this.confirm.confirm({
      header: this.translate.instant('notice.cancelTitle'),
      message: this.translate.instant('notice.cancelQuestion', { number: kayit.raporKayitNo }),
      acceptLabel: this.translate.instant('common.yes'),
      rejectLabel: this.translate.instant('common.no'),
      accept: () => {
        this.yukleniyor = true;
        this.api.iptalEt(kayit.id).subscribe({
          next: () => {
            this.yukleniyor = false;
            basariMesaji(
              this.messages,
              this.translate.instant('notice.cancelDone'),
              this.translate,
            );
            this.sorgula(this.sayfa);
          },
          error: (e: HttpErrorResponse) => {
            this.yukleniyor = false;
            islemHatasi(this.messages, e, this.translate);
            this.cdr.markForCheck();
          },
        });
      },
    });
  }

  private tahakkukKes(kayit: RaporKaydi): void {
    this.confirm.confirm({
      header: this.translate.instant('notice.assessmentTitle'),
      message: this.translate.instant('notice.assessmentQuestion', { number: kayit.raporKayitNo }),
      acceptLabel: this.translate.instant('common.yes'),
      rejectLabel: this.translate.instant('common.no'),
      accept: () => {
        this.yukleniyor = true;
        this.api.tahakkukKes(kayit.id).subscribe({
          next: (sonuc) => {
            this.yukleniyor = false;
            basariMesaji(
              this.messages,
              this.translate.instant('notice.assessmentDone', { number: sonuc.tahakkukFisNo }),
              this.translate,
            );
            this.sorgula(this.sayfa);
          },
          error: (e: HttpErrorResponse) => {
            this.yukleniyor = false;
            islemHatasi(this.messages, e, this.translate);
            this.cdr.markForCheck();
          },
        });
      },
    });
  }
}
