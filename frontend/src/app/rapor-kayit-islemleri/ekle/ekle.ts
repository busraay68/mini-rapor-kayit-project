import { TranslatePipe, TranslateService } from '@ngx-translate/core';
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
  imports: [TranslatePipe, RaporFormComponent, ButtonModule],
  templateUrl: './ekle.html',
})
export class EkleComponent {
  @ViewChild(RaporFormComponent) private editor!: RaporFormComponent;
  private readonly translate = inject(TranslateService);
  private readonly api = inject(RaporKayitApiService);
  private readonly router = inject(Router);
  private readonly confirm = inject(ConfirmationService);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);
  yukleniyor = false;

  kaydet(): void {
    if (this.yukleniyor || !this.editor.dogrula()) return;
    this.confirm.confirm({
      header: this.translate.instant('notice.createTitle'),
      message: this.translate.instant('notice.createQuestion'),
      acceptLabel: this.translate.instant('common.yes'),
      rejectLabel: this.translate.instant('common.cancel'),
      accept: () => {
        this.yukleniyor = true;
        this.api.ekle(this.editor.deger()).subscribe({
          next: (kayit) => {
            this.yukleniyor = false;
            basariMesaji(
              this.messages,
              this.translate.instant('notice.createDone', { number: kayit.raporKayitNo }),
              this.translate,
            );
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
