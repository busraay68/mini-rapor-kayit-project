import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { Router, RouterOutlet } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { HttpErrorResponse } from '@angular/common/http';
import { MessageService } from 'primeng/api';
import { RaporKayitApiService, GirisYanit } from '../rapor-kayit-api.service';
import { islemHatasi } from '../shared/rapor-yardimcilari';

@Component({
  selector: 'app-rapor-kayit-islemleri',
  standalone: true,
  imports: [RouterOutlet, ButtonModule],
  templateUrl: './rapor-kayit-islemleri.html',
})
export class RaporKayitIslemleriComponent implements OnInit {
  private readonly api = inject(RaporKayitApiService);
  private readonly router = inject(Router);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);

  kullanici: GirisYanit | null = null;
  oturumKontrolEdiliyor = true;

  ngOnInit(): void {
    this.api.oturum().subscribe({
      next: (kullanici) => {
        this.kullanici = kullanici;
        this.oturumKontrolEdiliyor = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.oturumKontrolEdiliyor = false;
        void this.router.navigate(['/giris']);
        this.cdr.markForCheck();
      },
    });
  }

  cikisYap(): void {
    this.api.cikis().subscribe({
      next: () => void this.router.navigate(['/giris']),
      error: (hata: HttpErrorResponse) => islemHatasi(this.messages, hata),
    });
  }
}
