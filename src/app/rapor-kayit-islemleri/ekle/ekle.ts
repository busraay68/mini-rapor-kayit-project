import { ChangeDetectorRef, Component, ViewChild, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { RaporKayitApiService } from '../../rapor-kayit-api.service';
import { basariMesaji } from '../../shared/rapor-yardimcilari';
import { RaporFormComponent } from '../rapor-form/rapor-form';

@Component({
  selector: 'app-ekle',
  standalone: true,
  imports: [RaporFormComponent, ButtonModule],
  templateUrl: './ekle.html',
})
export class EkleComponent {
  @ViewChild(RaporFormComponent) private editor!: RaporFormComponent;
  private readonly api = inject(RaporKayitApiService);
  private readonly router = inject(Router);
  private readonly confirm = inject(ConfirmationService);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);
  yukleniyor = false;

  kaydet(): void {
    if (this.yukleniyor || !this.editor.dogrula()) return;
    this.confirm.confirm({
      header: 'Kayıt Onayı',
      message: 'Rapor kaydını oluşturmak istiyor musunuz?',
      acceptLabel: 'Evet',
      rejectLabel: 'Vazgeç',
      accept: () => {
        this.yukleniyor = true;
        this.api.ekle(this.editor.deger()).subscribe({
          next: (kayit) => {
            this.yukleniyor = false;
            basariMesaji(this.messages, `${kayit.raporKayitNo} numaralı kayıt oluşturuldu.`);
            void this.router.navigate(['/rapor-kayit-islemleri/sorgula'], {
              queryParams: { raporKayitNo: kayit.raporKayitNo },
            });
            this.cdr.markForCheck();
          },
          error: (e: HttpErrorResponse) => {
            this.yukleniyor = false;
            this.editor.sunucuHatasi(e);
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
