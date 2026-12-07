import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { Component, ChangeDetectorRef, OnInit, inject } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { RaporKayitApiService } from '../rapor-kayit-api.service';
import { HttpErrorResponse } from '@angular/common/http';
import { alanHatasi, islemHatasi } from '../shared/rapor-yardimcilari';

@Component({
  selector: 'app-giris',
  standalone: true,
  imports: [TranslatePipe, ReactiveFormsModule, ButtonModule, InputTextModule],
  templateUrl: './giris.html',
})
export class GirisComponent implements OnInit {
  private readonly translate = inject(TranslateService);
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(RaporKayitApiService);
  private readonly router = inject(Router);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);
  readonly loginForm = this.fb.nonNullable.group({
    kullaniciKodu: ['', [Validators.required, Validators.pattern(/\S/)]],
    sifre: ['', [Validators.required, Validators.pattern(/\S/)]],
  });
  girisYukleniyor = false;

  hata(alan: 'kullaniciKodu' | 'sifre'): string {
    return alanHatasi(this.loginForm.controls[alan], `field.${alan}`, this.translate);
  }

  ngOnInit(): void {
    this.api.oturum().subscribe({
      next: () => void this.router.navigate(['/rapor-kayit-islemleri/sorgula']),
      error: (e: HttpErrorResponse) => {
        if (e.status !== 401) islemHatasi(this.messages, e, this.translate);
      },
    });
  }

  girisYap(): void {
    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }
    if (this.girisYukleniyor) return;
    this.girisYukleniyor = true;
    this.api.giris(this.loginForm.getRawValue()).subscribe({
      next: () => {
        this.girisYukleniyor = false;
        void this.router.navigate(['/rapor-kayit-islemleri/sorgula']);
        this.cdr.markForCheck();
      },
      error: (error: HttpErrorResponse) => {
        this.girisYukleniyor = false;
        if (error.status === 401) {
          this.messages.add({
            severity: 'error',
            summary: this.translate.instant('notice.signInFailed'),
            detail: this.translate.instant('notice.invalidCredentials'),
          });
        } else {
          islemHatasi(this.messages, error, this.translate, this.loginForm);
        }
        this.cdr.markForCheck();
      },
    });
  }
}
