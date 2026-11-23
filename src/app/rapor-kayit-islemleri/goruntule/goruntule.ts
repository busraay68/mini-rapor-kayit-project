import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { RaporKaydi, RaporKayitApiService } from '../../rapor-kayit-api.service';
import { DURUM_ETIKETLERI, islemHatasi } from '../../shared/rapor-yardimcilari';

type DetayAlani = keyof RaporKaydi;
@Component({
  selector: 'app-goruntule',
  standalone: true,
  imports: [RouterLink, DatePipe, ButtonModule],
  templateUrl: './goruntule.html',
})
export class GoruntuleComponent implements OnInit {
  private readonly api = inject(RaporKayitApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);

  readonly alanlar: { baslik: string; alan: DetayAlani; genis?: boolean }[] = [
    { baslik: 'Rapor Kayıt No', alan: 'raporKayitNo' },
    { baslik: 'Vergi Kimlik No', alan: 'vergiKimlikNo' },
    { baslik: 'T.C. Kimlik No', alan: 'tcKimlikNo' },
    { baslik: 'Ad Soyad / Ünvan', alan: 'unvan' },
    { baslik: 'Vergi Kodu', alan: 'vergiKodu' },
    { baslik: 'Vergi Adı', alan: 'vergiAdi' },
    { baslik: 'Ana Rapor Türü', alan: 'anaRaporTuruAdi' },
    { baslik: 'Rapor Türü', alan: 'raporTuruAdi' },
    { baslik: 'Düzenleme Tarihi', alan: 'duzenlemeTarihi' },
    { baslik: 'Rapor Tarihi', alan: 'raporTarihi' },
    { baslik: 'Rapor Numarası', alan: 'raporNumarasi' },
    { baslik: 'Durum', alan: 'durum' },
    { baslik: 'Tahakkuk Fiş No', alan: 'tahakkukFisNo' },
    { baslik: 'Açıklama', alan: 'aciklama', genis: true },
  ];
  kayit: RaporKaydi | null = null;

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) return;
    this.api.goruntule(id).subscribe({
      next: (kayit) => {
        this.kayit = kayit;
        this.cdr.markForCheck();
      },
      error: (e: HttpErrorResponse) => islemHatasi(this.messages, e),
    });
  }

  detayDegeri(rapor: RaporKaydi, alan: DetayAlani): string {
    if (alan === 'durum') return DURUM_ETIKETLERI[rapor.durum];
    const deger = rapor[alan];
    if (!deger) return '—';
    if ((alan === 'duzenlemeTarihi' || alan === 'raporTarihi') && typeof deger === 'string') {
      const [y, m, d] = deger.split('-');
      return `${d}.${m}.${y}`;
    }
    return String(deger);
  }
}
