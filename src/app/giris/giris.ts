import { Component, ChangeDetectorRef, OnInit, inject } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { MessageService } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';
import { RaporKayitApiService } from '../rapor-kayit-api.service';
import { HttpErrorResponse } from '@angular/common/http';
import { apiHataMesaji } from '../shared/rapor-yardimcilari';

@Component({
  selector: 'app-giris',
  standalone: true,
  imports: [ReactiveFormsModule, ButtonModule, InputTextModule],
  templateUrl: './giris.html',
})
export class GirisComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(RaporKayitApiService);
  private readonly router = inject(Router);
  private readonly messages = inject(MessageService);
  private readonly cdr = inject(ChangeDetectorRef);
  readonly loginForm = this.fb.nonNullable.group({
    kullaniciKodu: ['', Validators.required],
    sifre: ['', Validators.required],
  });
  girisYukleniyor = false;

  ngOnInit(): void {
    this.api.oturum().subscribe({
      next: () => void this.router.navigate(['/rapor-kayit-islemleri/sorgula']),
      error: () => {},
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
        this.messages.add({
          severity: 'error',
          summary: 'Giriş başarısız',
          detail: error.status === 401 ? 'Kullanıcı kodu veya şifre hatalı.' : apiHataMesaji(error),
        });
        this.cdr.markForCheck();
      },
    });
  }
}
