import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { RaporKaydi, RaporKayitApiService } from '../../rapor-kayit-api.service';
import {
  DURUM_ETIKETLERI,
  alanHatasi,
  basariMesaji,
  bugununTarihi,
  islemHatasi,
  sunucuAlanHatalari,
  tarihGecerliMi,
} from '../../shared/rapor-yardimcilari';

type CevapAlani = 'cevapTarihi' | 'cevapNumarasi' | 'sonuc';

@Component({
  selector: 'app-cevap-kaydi',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe, ButtonModule, InputTextModule, TextareaModule],
  templateUrl: './cevap-kaydi.html',
})
export class CevapKaydiComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(RaporKayitApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly confirm = inject(ConfirmationService);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);

  readonly form = this.fb.nonNullable.group({
    cevapTarihi: [bugununTarihi(), Validators.required],
    cevapNumarasi: ['', [Validators.required, Validators.maxLength(20), Validators.pattern(/\S/)]],
    sonuc: ['', [Validators.required, Validators.maxLength(255), Validators.pattern(/\S/)]],
  });
  readonly alanlar: { ad: CevapAlani; etiket: string; tur: 'tarih' | 'metin' | 'aciklama' }[] = [
    { ad: 'cevapTarihi', etiket: 'Cevap Tarihi', tur: 'tarih' },
    { ad: 'cevapNumarasi', etiket: 'Cevap Numarası', tur: 'metin' },
    { ad: 'sonuc', etiket: 'Sonuç', tur: 'aciklama' },
  ];
  readonly durumEtiketleri = DURUM_ETIKETLERI;
  readonly bugun = bugununTarihi();
  kayit: RaporKaydi | null = null;
  yukleniyor = false;

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      this.vazgec();
      return;
    }
    this.api.goruntule(id).subscribe({
      next: (kayit) => {
        if (
          kayit.durum !== 'KAYITLI' ||
          kayit.anaRaporTuruAdi !== 'Teftiş Raporu' ||
          !!kayit.cevapKayit
        ) {
          this.messages.add({
            severity: 'warn',
            summary: 'Cevap Kaydı',
            detail: 'Bu rapora cevap kaydı yapılamaz.',
          });
          this.vazgec();
          return;
        }
        this.kayit = kayit;
        this.cdr.markForCheck();
      },
      error: (e: HttpErrorResponse) => {
        islemHatasi(this.messages, e);
        this.vazgec();
      },
    });
  }

  hata(alan: CevapAlani): string {
    return alanHatasi(
      this.form.controls[alan],
      `${this.alanlar.find((a) => a.ad === alan)?.etiket} zorunludur.`,
    );
  }

  kaydet(): void {
    if (!this.kayit || this.yukleniyor) return;
    this.form.markAllAsTouched();
    const deger = this.form.getRawValue();
    if (!tarihGecerliMi(deger.cevapTarihi)) {
      this.form.controls.cevapTarihi.setErrors({ gecersizTarih: true });
    } else if (deger.cevapTarihi > bugununTarihi()) {
      this.form.controls.cevapTarihi.setErrors({ gelecekTarih: true });
    } else if (this.kayit.raporTarihi && deger.cevapTarihi < this.kayit.raporTarihi) {
      this.form.controls.cevapTarihi.setErrors({ minTarih: true });
    }
    if (this.form.invalid) return;

    const id = this.kayit.id;
    this.confirm.confirm({
      header: 'Cevap Kaydı Onayı',
      message: `${this.kayit.raporKayitNo} numaralı rapora cevap kaydı oluşturulsun mu?`,
      acceptLabel: 'Evet',
      rejectLabel: 'Hayır',
      accept: () => {
        this.yukleniyor = true;
        this.api.cevapKaydet(id, deger).subscribe({
          next: () => {
            this.yukleniyor = false;
            basariMesaji(this.messages, 'Cevap kaydı başarıyla oluşturuldu.');
            void this.router.navigate(['/rapor-kayit-islemleri/sorgula'], {
              queryParams: { raporKayitNo: this.kayit?.raporKayitNo },
            });
          },
          error: (e: HttpErrorResponse) => {
            this.yukleniyor = false;
            if (!sunucuAlanHatalari(this.form, e)) islemHatasi(this.messages, e);
            this.cdr.markForCheck();
          },
        });
      },
    });
  }

  vazgec(): void {
    void this.router.navigate(['/rapor-kayit-islemleri/sorgula']);
  }
}
