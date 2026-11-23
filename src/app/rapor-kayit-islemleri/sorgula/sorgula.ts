import { ChangeDetectorRef, Component, DestroyRef, OnInit, inject } from '@angular/core';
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
import { of, switchMap, tap } from 'rxjs';
import {
  Durum,
  RaporKaydi,
  RaporKayitApiService,
  Referans,
  Sayfa,
} from '../../rapor-kayit-api.service';
import {
  DURUM_ETIKETLERI,
  alanHatasi,
  basariMesaji,
  bugununTarihi,
  islemHatasi,
  tarihGecerliMi,
  tcknDogrula,
} from '../../shared/rapor-yardimcilari';
import {
  RaporIslem,
  RaporIslemButonlariComponent,
} from '../rapor-islem-butonlari/rapor-islem-butonlari';

type MetinFiltreAdi = 'raporKayitNo' | 'vergiKimlikNo' | 'tcKimlikNo';
const SUTUN_ALANLARI: Record<string, keyof RaporKaydi> = {
  'Rapor Kayıt No': 'raporKayitNo',
  'Vergi Kimlik No': 'vergiKimlikNo',
  'T.C. Kimlik No': 'tcKimlikNo',
  Ünvan: 'unvan',
  'Vergi Kodu': 'vergiKodu',
  'Vergi Adı': 'vergiAdi',
  'Ana Rapor Türü': 'anaRaporTuruAdi',
  'Rapor Türü': 'raporTuruAdi',
  'Tahakkuk Fiş No': 'tahakkukFisNo',
};

@Component({
  selector: 'app-sorgula',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    TableModule,
    MultiSelectModule,
    SelectModule,
    ButtonModule,
    InputTextModule,
    TagModule,
    RaporIslemButonlariComponent,
  ],
  templateUrl: './sorgula.html',
})
export class SorgulaComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(RaporKayitApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly confirm = inject(ConfirmationService);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly destroyRef = inject(DestroyRef);

  readonly queryForm = this.fb.nonNullable.group({
    raporKayitNo: [''],
    vergiKimlikNo: ['', Validators.pattern(/^\d{10}$/)],
    tcKimlikNo: ['', tcknDogrula],
    baslangicTarihi: [''],
    bitisTarihi: [''],
    anaRaporTuruId: [''],
    raporTuruId: [''],
    durum: [''],
  });
  readonly metinFiltreleri: { ad: MetinFiltreAdi; etiket: string; uzunluk: number }[] = [
    { ad: 'raporKayitNo', etiket: 'Rapor Kayıt No', uzunluk: 32 },
    { ad: 'vergiKimlikNo', etiket: 'Vergi Kimlik No', uzunluk: 10 },
    { ad: 'tcKimlikNo', etiket: 'T.C. Kimlik No', uzunluk: 11 },
  ];
  readonly durumlar = Object.entries(DURUM_ETIKETLERI).map(([value, label]) => ({ value, label }));
  readonly durumEtiketleri = DURUM_ETIKETLERI;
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
  sonuc: Sayfa<RaporKaydi> | null = null;
  seciliKayit: RaporKaydi | null = null;
  gorunenSutunlar = new Set(this.sutunlar);
  secilenSutunlar = this.sutunlar.slice(1);
  sayfa = 0;
  sayfaBoyutu = 10;
  readonly sayfaBoyutlari = [10, 25, 50, 100];
  yukleniyor = false;
  sorgulandi = false;
  tarihHatasi = '';
  readonly bugun = bugununTarihi();

  ngOnInit(): void {
    this.queryForm.controls.raporTuruId.disable({ emitEvent: false });
    this.queryForm.controls.anaRaporTuruId.valueChanges
      .pipe(
        tap(() => {
          this.raporTurleri = [];
          this.queryForm.controls.raporTuruId.reset('', { emitEvent: false });
          this.queryForm.controls.raporTuruId.disable({ emitEvent: false });
        }),
        switchMap((id) => (id ? this.api.raporTurleri(id) : of([] as Referans[]))),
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
        error: (e: HttpErrorResponse) => islemHatasi(this.messages, e),
      });

    this.api.anaTurler().subscribe({
      next: (turler) => {
        this.anaTurListesi = turler;
        this.cdr.markForCheck();
      },
      error: (e: HttpErrorResponse) => islemHatasi(this.messages, e),
    });
    const raporKayitNo = this.route.snapshot.queryParamMap.get('raporKayitNo');
    if (raporKayitNo) {
      this.queryForm.controls.raporKayitNo.setValue(raporKayitNo);
      this.sorgula();
    }
  }

  alanHatasi(ad: MetinFiltreAdi): string {
    const varsayilan =
      ad === 'tcKimlikNo'
        ? 'Geçerli bir T.C. Kimlik Numarası giriniz.'
        : ad === 'vergiKimlikNo'
          ? 'Vergi Kimlik No 10 haneli olmalıdır.'
          : '';
    return alanHatasi(this.queryForm.controls[ad], varsayilan);
  }

  sorgula(sayfa = 0): void {
    this.queryForm.markAllAsTouched();
    this.tarihHatasi = '';
    if (this.queryForm.invalid) return;
    const deger = this.queryForm.getRawValue();
    const tarihler = [deger.baslangicTarihi, deger.bitisTarihi].filter(Boolean);
    if (tarihler.some((t) => !tarihGecerliMi(t) || t > bugununTarihi())) {
      this.tarihHatasi = 'Geçerli ve gelecekte olmayan tarihler giriniz.';
      return;
    }
    if (deger.baslangicTarihi && deger.bitisTarihi && deger.baslangicTarihi > deger.bitisTarihi) {
      this.tarihHatasi = 'Başlangıç tarihi bitiş tarihinden sonra olamaz.';
      return;
    }

    this.seciliKayit = null;
    this.sorgulandi = true;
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
          islemHatasi(this.messages, e, this.queryForm);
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
  }

  boyutDegistir(deger: number): void {
    this.sayfaBoyutu = Number(deger);
    this.sorgula();
  }
  sutunDegistir(liste: string[]): void {
    this.gorunenSutunlar = new Set(['Seç', ...liste]);
  }
  hucreDegeri(kayit: RaporKaydi, sutun: string): string {
    const alan = SUTUN_ALANLARI[sutun];
    return alan ? String(kayit[alan] ?? '—') : '—';
  }
  durumYaz(kayit: RaporKaydi): string {
    return DURUM_ETIKETLERI[kayit.durum];
  }
  durumRengi(kayit: RaporKaydi): 'info' | 'success' | 'danger' | 'secondary' {
    switch (kayit.durum) {
      case 'KAYITLI':
        return 'info';
      case 'CEVAPLANDI':
        return 'success';
      case 'IPTAL':
        return 'danger';
      case 'TAHAKKUK_KESILDI':
        return 'secondary';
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
      header: 'İptal Onayı',
      message: `${kayit.raporKayitNo} numaralı rapor iptal edilsin mi?`,
      acceptLabel: 'Evet',
      rejectLabel: 'Hayır',
      accept: () => {
        this.yukleniyor = true;
        this.api.iptalEt(kayit.id).subscribe({
          next: () => {
            this.yukleniyor = false;
            basariMesaji(this.messages, 'Rapor kaydı iptal edildi.');
            this.sorgula(this.sayfa);
          },
          error: (e: HttpErrorResponse) => {
            this.yukleniyor = false;
            islemHatasi(this.messages, e);
            this.cdr.markForCheck();
          },
        });
      },
    });
  }

  private tahakkukKes(kayit: RaporKaydi): void {
    this.confirm.confirm({
      header: 'Tahakkuk Kes Onayı',
      message: `${kayit.raporKayitNo} numaralı rapor için tahakkuk kesilsin mi?`,
      acceptLabel: 'Evet',
      rejectLabel: 'Hayır',
      accept: () => {
        this.yukleniyor = true;
        this.api.tahakkukKes(kayit.id).subscribe({
          next: (sonuc) => {
            this.yukleniyor = false;
            basariMesaji(this.messages, `Tahakkuk kesildi. Fiş No: ${sonuc.tahakkukFisNo}`);
            this.sorgula(this.sayfa);
          },
          error: (e: HttpErrorResponse) => {
            this.yukleniyor = false;
            islemHatasi(this.messages, e);
            this.cdr.markForCheck();
          },
        });
      },
    });
  }
}
