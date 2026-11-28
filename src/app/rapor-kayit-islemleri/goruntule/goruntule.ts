import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe, formatDate } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { RaporKaydi, RaporKayitApiService } from '../../rapor-kayit-api.service';
import { islemHatasi } from '../../shared/rapor-yardimcilari';

type DetayAlani = keyof RaporKaydi;
@Component({
  selector: 'app-goruntule',
  standalone: true,
  imports: [TranslatePipe, RouterLink, DatePipe, ButtonModule],
  templateUrl: './goruntule.html',
})
export class GoruntuleComponent implements OnInit {
  readonly translate = inject(TranslateService);
  private readonly api = inject(RaporKayitApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);

  readonly alanlar: { baslik: string; alan: DetayAlani; genis?: boolean }[] = [
    { baslik: 'field.raporKayitNo', alan: 'raporKayitNo' },
    { baslik: 'field.vergiKimlikNo', alan: 'vergiKimlikNo' },
    { baslik: 'field.tcKimlikNo', alan: 'tcKimlikNo' },
    { baslik: 'field.unvan', alan: 'unvan' },
    { baslik: 'field.vergiKodu', alan: 'vergiKodu' },
    { baslik: 'field.vergiAdi', alan: 'vergiAdi' },
    { baslik: 'field.anaRaporTuruAdi', alan: 'anaRaporTuruAdi' },
    { baslik: 'field.raporTuruAdi', alan: 'raporTuruAdi' },
    { baslik: 'field.duzenlemeTarihi', alan: 'duzenlemeTarihi' },
    { baslik: 'field.raporTarihi', alan: 'raporTarihi' },
    { baslik: 'field.raporNumarasi', alan: 'raporNumarasi' },
    { baslik: 'field.durum', alan: 'durum' },
    { baslik: 'field.tahakkukFisNo', alan: 'tahakkukFisNo' },
    { baslik: 'field.aciklama', alan: 'aciklama', genis: true },
  ];
  kayit: RaporKaydi | null = null;
  yuklemeHatasi = false;

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) return;
    this.api.goruntule(id).subscribe({
      next: (kayit) => {
        this.kayit = kayit;
        this.cdr.markForCheck();
      },
      error: (e: HttpErrorResponse) => {
        this.yuklemeHatasi = true;
        islemHatasi(this.messages, e, this.translate);
        this.cdr.markForCheck();
      },
    });
  }

  detayDegeri(rapor: RaporKaydi, alan: DetayAlani): string {
    if (alan === 'durum') return this.translate.instant(`durum.${rapor.durum}`);
    const deger = rapor[alan];
    if (!deger) return '—';
    if ((alan === 'duzenlemeTarihi' || alan === 'raporTarihi') && typeof deger === 'string') {
      return formatDate(deger, 'dd.MM.yyyy', 'tr');
    }
    return String(deger);
  }
}
