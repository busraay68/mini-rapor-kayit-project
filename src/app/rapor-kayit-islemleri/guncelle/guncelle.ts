import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { ChangeDetectorRef, Component, OnInit, ViewChild, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { RaporKaydi, RaporKayitApiService } from '../../rapor-kayit-api.service';
import { basariMesaji, islemHatasi } from '../../shared/rapor-yardimcilari';
import { RaporFormComponent } from '../rapor-form/rapor-form';

@Component({
  selector: 'app-guncelle',
  standalone: true,
  imports: [TranslatePipe, RaporFormComponent, ButtonModule, InputTextModule],
  templateUrl: './guncelle.html',
})
export class GuncelleComponent implements OnInit {
  @ViewChild(RaporFormComponent) private editor!: RaporFormComponent;
  private readonly translate = inject(TranslateService);
  private readonly api = inject(RaporKayitApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly confirm = inject(ConfirmationService);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);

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
        if (kayit.durum !== 'KAYITLI') {
          this.messages.add({
            severity: 'warn',
            summary: this.translate.instant('notice.updateName'),
            detail: this.translate.instant('notice.updateNotAllowed'),
          });
          this.vazgec();
          return;
        }
        this.kayit = kayit;
        this.cdr.markForCheck();
      },
      error: (e: HttpErrorResponse) => {
        islemHatasi(this.messages, e, this.translate);
        this.vazgec();
      },
    });
  }

  guncelle(): void {
    if (!this.kayit || this.yukleniyor || !this.editor.dogrula()) return;
    const id = this.kayit.id;
    this.confirm.confirm({
      header: this.translate.instant('notice.updateTitle'),
      message: this.translate.instant('notice.updateQuestion'),
      acceptLabel: this.translate.instant('common.yes'),
      rejectLabel: this.translate.instant('common.no'),
      accept: () => {
        this.yukleniyor = true;
        this.api.guncelle(id, this.editor.guncellemeDegeri()).subscribe({
          next: () => {
            this.yukleniyor = false;
            basariMesaji(
              this.messages,
              this.translate.instant('notice.updateDone'),
              this.translate,
            );
            void this.router.navigate(['/rapor-kayit-islemleri/sorgula'], {
              queryParams: { raporKayitNo: this.kayit?.raporKayitNo },
            });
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
