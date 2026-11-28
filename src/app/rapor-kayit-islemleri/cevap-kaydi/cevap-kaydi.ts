import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { DatePickerModule } from 'primeng/datepicker';
import { TextareaModule } from 'primeng/textarea';
import { RaporKaydi, RaporKayitApiService } from '../../rapor-kayit-api.service';
import {
  alanHatasi,
  basariMesaji,
  bugununTarihi,
  islemHatasi,
  tarihGecerliMi,
  tarihDogrula,
} from '../../shared/rapor-yardimcilari';

type CevapAlani = 'cevapTarihi' | 'cevapNumarasi' | 'sonuc';

@Component({
  selector: 'app-cevap-kaydi',
  standalone: true,
  imports: [
    TranslatePipe,
    ReactiveFormsModule,
    DatePipe,
    ButtonModule,
    InputTextModule,
    DatePickerModule,
    TextareaModule,
  ],
  templateUrl: './cevap-kaydi.html',
})
export class CevapKaydiComponent implements OnInit {
  readonly translate = inject(TranslateService);
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(RaporKayitApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly confirm = inject(ConfirmationService);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);

  readonly form = this.fb.nonNullable.group({
    cevapTarihi: [bugununTarihi(), [Validators.required, tarihDogrula]],
    cevapNumarasi: ['', [Validators.required, Validators.maxLength(20), Validators.pattern(/\S/)]],
    sonuc: ['', [Validators.required, Validators.maxLength(255), Validators.pattern(/\S/)]],
  });
  readonly alanlar: { ad: CevapAlani; etiket: string; tur: 'tarih' | 'metin' | 'aciklama' }[] = [
    { ad: 'cevapTarihi', etiket: 'field.cevapTarihi', tur: 'tarih' },
    { ad: 'cevapNumarasi', etiket: 'field.cevapNumarasi', tur: 'metin' },
    { ad: 'sonuc', etiket: 'field.sonuc', tur: 'aciklama' },
  ];
  readonly bugun = bugununTarihi();
  readonly bugunDate = new Date();
  ilkCevapTarihi: Date | undefined;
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
            summary: this.translate.instant('page.response'),
            detail: this.translate.instant('notice.responseNotAllowed'),
          });
          this.vazgec();
          return;
        }
        this.kayit = kayit;
        if (kayit.raporTarihi && tarihGecerliMi(kayit.raporTarihi)) {
          const [yil, ay, gun] = kayit.raporTarihi.split('-').map(Number);
          this.ilkCevapTarihi = new Date(yil, ay - 1, gun);
        }
        this.cdr.markForCheck();
      },
      error: (e: HttpErrorResponse) => {
        islemHatasi(this.messages, e, this.translate);
        this.vazgec();
      },
    });
  }

  hata(alan: CevapAlani): string {
    return alanHatasi(this.form.controls[alan], `field.${alan}`, this.translate);
  }

  kaydet(): void {
    if (!this.kayit || this.yukleniyor) return;
    this.form.markAllAsTouched();
    const deger = this.form.getRawValue();
    if (!tarihGecerliMi(deger.cevapTarihi)) {
      this.form.controls.cevapTarihi.setErrors({
        ...this.form.controls.cevapTarihi.errors,
        gecersizTarih: true,
      });
    } else if (deger.cevapTarihi > bugununTarihi()) {
      this.form.controls.cevapTarihi.setErrors({
        ...this.form.controls.cevapTarihi.errors,
        gelecekTarih: true,
      });
    } else if (this.kayit.raporTarihi && deger.cevapTarihi < this.kayit.raporTarihi) {
      this.form.controls.cevapTarihi.setErrors({
        ...this.form.controls.cevapTarihi.errors,
        minTarih: true,
      });
    }
    if (this.form.invalid) return;

    const id = this.kayit.id;
    this.confirm.confirm({
      header: this.translate.instant('notice.responseTitle'),
      message: this.translate.instant('notice.responseQuestion', {
        number: this.kayit.raporKayitNo,
      }),
      acceptLabel: this.translate.instant('common.yes'),
      rejectLabel: this.translate.instant('common.no'),
      accept: () => {
        this.yukleniyor = true;
        this.api.cevapKaydet(id, deger).subscribe({
          next: () => {
            this.yukleniyor = false;
            basariMesaji(
              this.messages,
              this.translate.instant('notice.responseDone'),
              this.translate,
            );
            void this.router.navigate(['/rapor-kayit-islemleri/sorgula'], {
              queryParams: { raporKayitNo: this.kayit?.raporKayitNo },
            });
          },
          error: (e: HttpErrorResponse) => {
            this.yukleniyor = false;
            islemHatasi(this.messages, e, this.translate, this.form);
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
