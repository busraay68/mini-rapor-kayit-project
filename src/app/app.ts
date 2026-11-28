import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterOutlet } from '@angular/router';
import { ToastModule } from 'primeng/toast';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { SelectButtonModule } from 'primeng/selectbutton';
import { ConfirmationService, MessageService } from 'primeng/api';
import { PrimeNG } from 'primeng/config';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    RouterOutlet,
    ToastModule,
    ConfirmDialogModule,
    TranslatePipe,
    FormsModule,
    SelectButtonModule,
  ],
  providers: [ConfirmationService, MessageService],
  templateUrl: './app.html',
})
export class AppComponent {
  readonly translate = inject(TranslateService);
  private readonly primeng = inject(PrimeNG);

  readonly diller = [
    { label: 'TR', value: 'tr' },
    { label: 'EN', value: 'en' },
  ];

  dilDegistir(dil: 'tr' | 'en'): void {
    if (this.translate.currentLang() === dil) return;

    this.translate.use(dil).subscribe(() => {
      this.primeng.setTranslation(
        this.translate.instant('primeng') as Parameters<PrimeNG['setTranslation']>[0],
      );

      if (typeof localStorage !== 'undefined') localStorage.setItem('rapor-language', dil);

      if (typeof document !== 'undefined') document.documentElement.lang = dil;
    });
  }
}
