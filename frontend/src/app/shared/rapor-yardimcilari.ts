import { HttpErrorResponse } from '@angular/common/http';
import { AbstractControl, ValidationErrors } from '@angular/forms';
import { TranslateService } from '@ngx-translate/core';
import { MessageService } from 'primeng/api';

export const DURUMLAR = ['KAYITLI', 'CEVAPLANDI', 'IPTAL', 'TAHAKKUK_KESILDI'] as const;

export function tcknDogrula(control: AbstractControl): ValidationErrors | null {
  const deger = String(control.value ?? '');
  if (deger === '') return null;
  // Önce karakter hatası: "123abc" girildiğinde hane sayısı mesajı göstermemeliyiz.
  if (!/^\d+$/.test(deger)) return { tcknDigits: true };
  if (deger.length !== 11)
    return { tcknLength: { requiredLength: 11, actualLength: deger.length } };
  if (deger.startsWith('0')) return { tcknLeadingZero: true };
  const sayilar = Array.from(deger, Number);
  const tek = sayilar[0] + sayilar[2] + sayilar[4] + sayilar[6] + sayilar[8];
  const cift = sayilar[1] + sayilar[3] + sayilar[5] + sayilar[7];
  const onuncu = (((tek * 7 - cift) % 10) + 10) % 10;
  const onbirinci = sayilar.slice(0, 10).reduce((toplam, sayi) => toplam + sayi, 0) % 10;
  return sayilar[9] === onuncu && sayilar[10] === onbirinci ? null : { tcknChecksum: true };
}

export function vknDogrula(control: AbstractControl): ValidationErrors | null {
  const deger = String(control.value ?? '');
  if (deger === '') return null;
  if (!/^\d+$/.test(deger)) return { vknDigits: true };
  return deger.length === 10
    ? null
    : { vknLength: { requiredLength: 10, actualLength: deger.length } };
}

export function bugununTarihi(): string {
  const tarih = new Date();
  const ay = String(tarih.getMonth() + 1).padStart(2, '0');
  const gun = String(tarih.getDate()).padStart(2, '0');
  return `${tarih.getFullYear()}-${ay}-${gun}`;
}

export function tarihGecerliMi(tarih: string): boolean {
  const sonuc = /^(\d{4})-(\d{2})-(\d{2})$/.exec(tarih);
  if (!sonuc) return false;
  const yil = Number(sonuc[1]);
  const ay = Number(sonuc[2]);
  const gun = Number(sonuc[3]);
  const kontrol = new Date(yil, ay - 1, gun);
  return (
    kontrol.getFullYear() === yil && kontrol.getMonth() + 1 === ay && kontrol.getDate() === gun
  );
}

export function tarihDogrula(control: AbstractControl): ValidationErrors | null {
  const deger = String(control.value ?? '');
  if (!deger) return null;
  if (!tarihGecerliMi(deger)) return { gecersizTarih: true };
  return deger > bugununTarihi() ? { gelecekTarih: true } : null;
}

function sunucuAlanMesaji(mesaj: string, alanKey: string, translate: TranslateService): string {
  if (translate.currentLang() !== 'en') return mesaj;
  const zorunluAlanlar = new Set([
    'Ad Soyad / Ünvan zorunludur.',
    'Vergi kodu zorunludur.',
    'Ana rapor türü zorunludur.',
    'Rapor türü zorunludur.',
    'Düzenleme tarihi zorunludur.',
    'Rapor tarihi zorunludur.',
    'Rapor numarası zorunludur.',
  ]);
  const field = translate.instant(alanKey);
  if (zorunluAlanlar.has(mesaj)) return translate.instant('validation.required', { field });
  if (mesaj === 'Vergi Kimlik No 10 haneli olmalıdır.')
    return translate.instant('validation.vknLength');
  if (mesaj === 'Geçersiz T.C. Kimlik Numarası')
    return translate.instant('validation.tcknChecksum');
  if (mesaj === 'Rapor numarası en fazla 50 karakter olabilir.') {
    return translate.instant('validation.maxLengthDetailed', { field, max: 50 });
  }
  if (mesaj === 'Açıklama en fazla 255 karakter olabilir.') {
    return translate.instant('validation.maxLengthDetailed', { field, max: 255 });
  }
  if (
    mesaj === 'Düzenleme tarihi ileri bir tarih olamaz.' ||
    mesaj === 'Rapor tarihi ileri bir tarih olamaz.'
  ) {
    return translate.instant('validation.futureDate');
  }
  return mesaj;
}

export function alanHatasi(
  control: AbstractControl,
  alanKey: string,
  translate: TranslateService,
): string {
  if (!control.touched && !control.dirty) return '';
  const sunucu = control.getError('server');
  if (typeof sunucu === 'string' && sunucu.length > 0)
    return sunucuAlanMesaji(sunucu, alanKey, translate);
  const field = translate.instant(alanKey);
  if (control.hasError('required')) return translate.instant('validation.required', { field });
  if (control.hasError('tcknDigits')) return translate.instant('validation.tcknDigits');
  const tcknLength = control.getError('tcknLength');
  if (tcknLength) return translate.instant('validation.tcknLength');
  if (control.hasError('tcknLeadingZero')) return translate.instant('validation.tcknLeadingZero');
  if (control.hasError('tcknChecksum') || control.hasError('tckn'))
    return translate.instant('validation.tcknChecksum');
  if (control.hasError('vknDigits')) return translate.instant('validation.vknDigits');
  const vknLength = control.getError('vknLength');
  if (vknLength) return translate.instant('validation.vknLength');
  if (control.hasError('gecersizTarih')) return translate.instant('validation.invalidDate');
  if (control.hasError('gelecekTarih')) return translate.instant('validation.futureDate');
  if (control.hasError('tarihAraligi')) return translate.instant('validation.reportAfterIssue');
  if (control.hasError('minTarih')) return translate.instant('validation.responseBeforeReport');
  const max = control.getError('maxlength');
  if (max)
    return translate.instant('validation.maxLengthDetailed', { field, max: max.requiredLength });
  const min = control.getError('minlength');
  if (min)
    return translate.instant('validation.minLengthDetailed', { field, min: min.requiredLength });
  if (control.hasError('pattern')) {
    if (
      [
        'field.cevapNumarasi',
        'field.sonuc',
        'field.raporNumarasi',
        'field.unvan',
        'field.kullaniciKodu',
        'field.sifre',
      ].includes(alanKey)
    ) {
      return translate.instant('validation.nonBlank', { field });
    }
    return translate.instant('validation.invalidValue', { field });
  }
  return control.invalid ? translate.instant('validation.invalidValue', { field }) : '';
}

export interface ApiProblem {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
  kod?: string;
  hataId?: string;
  alanHatalari?: Record<string, string>;
  mesaj?: string;
  message?: string;
}

function problemGovdesi(error: HttpErrorResponse): ApiProblem {
  return error.error && typeof error.error === 'object' && !Array.isArray(error.error)
    ? (error.error as ApiProblem)
    : {};
}

function metinMi(deger: unknown): deger is string {
  return typeof deger === 'string' && /\S/.test(deger);
}

function hataKoduMesaji(kod: string | undefined, translate: TranslateService): string | null {
  if (!kod || !/^[A-Z][A-Z0-9_]*$/.test(kod)) return null;
  const key = `apiErrors.${kod}`;
  const metin = translate.instant(key);
  return metin !== key ? metin : null;
}

export function apiHataMesaji(error: HttpErrorResponse, translate: TranslateService): string {
  if (error.status === 0) return translate.instant('errors.offline');
  if (error.status >= 500) return translate.instant('errors.server');
  const govde = problemGovdesi(error);
  // 401 Giriş endpointinde ayrı ele alınır; diğerlerinde oturum/erişim güvenliği önde.
  if (error.status === 401) return translate.instant('errors.unauthorized');
  if (error.status === 403) return translate.instant('errors.forbidden');
  const ayrinti = [govde.detail, govde.mesaj, govde.message].find(metinMi);
  const kod = hataKoduMesaji(govde.kod, translate);

  if (translate.currentLang() === 'en' && kod) return kod;
  if (ayrinti) return ayrinti;
  if (kod) return kod;
  if (error.status === 404) return translate.instant('errors.notFound');
  if (error.status === 409) return translate.instant('errors.conflict');
  if (error.status === 400) return translate.instant('errors.badRequest');
  return translate.instant('errors.unknown', { status: error.status });
}

const ALAN_ESLEMESI: Record<string, string> = {
  duzenlemeTarihiBaslangic: 'baslangicTarihi',
  duzenlemeTarihiBitis: 'bitisTarihi',
};

export function sunucuAlanHatalari(form: AbstractControl, error: HttpErrorResponse): Set<string> {
  const gosterilen = new Set<string>();
  if (error.status === 0 || error.status === 401 || error.status === 403 || error.status >= 500)
    return gosterilen;
  const alanlar = problemGovdesi(error).alanHatalari;
  if (!alanlar || typeof alanlar !== 'object' || Array.isArray(alanlar)) return gosterilen;
  for (const [alan, mesaj] of Object.entries(alanlar)) {
    if (!metinMi(mesaj)) continue;
    const kontrol = form.get(ALAN_ESLEMESI[alan] ?? alan);
    if (!kontrol) continue;
    kontrol.setErrors({ ...kontrol.errors, server: mesaj });
    kontrol.markAsTouched();
    gosterilen.add(alan);
  }
  return gosterilen;
}

export function islemHatasi(
  messages: MessageService,
  error: HttpErrorResponse,
  translate: TranslateService,
  form?: AbstractControl,
): void {
  const govde = problemGovdesi(error);
  if (error.status === 0 || error.status === 401 || error.status === 403 || error.status >= 500) {
    messages.add({
      severity: 'error',
      summary: translate.instant('common.error'),
      detail: apiHataMesaji(error, translate),
    });
    return;
  }
  const gosterilen = form ? sunucuAlanHatalari(form, error) : new Set<string>();
  const tumAlanlar =
    govde.alanHatalari &&
    typeof govde.alanHatalari === 'object' &&
    !Array.isArray(govde.alanHatalari)
      ? Object.entries(govde.alanHatalari).filter(([, mesaj]) => metinMi(mesaj))
      : [];
  const eslesmeyen = tumAlanlar.filter(([alan]) => !gosterilen.has(alan));
  if (eslesmeyen.length > 0) {
    messages.add({
      severity: 'error',
      summary: translate.instant('common.error'),
      detail: eslesmeyen.map(([alan, mesaj]) => `${alan}: ${mesaj}`).join(' · '),
    });
  }

  const genelAciklama = [govde.detail, govde.mesaj, govde.message].find(metinMi);
  const siradanKod = ['ALAN_DOGRULAMA', 'PARAMETRE_DOGRULAMA', 'GECERSIZ_ISTEK'];
  if (gosterilen.size > 0 && eslesmeyen.length === 0) {
    if (
      genelAciklama &&
      !tumAlanlar.some(([, mesaj]) => mesaj === genelAciklama) &&
      !siradanKod.includes(govde.kod ?? '')
    ) {
      messages.add({
        severity: 'error',
        summary: translate.instant('common.error'),
        detail: apiHataMesaji(error, translate),
      });
    }
    return;
  }
  if (eslesmeyen.length > 0) return;
  messages.add({
    severity: 'error',
    summary: translate.instant('common.error'),
    detail: apiHataMesaji(error, translate),
  });
}

export function basariMesaji(
  messages: MessageService,
  mesaj: string,
  translate: TranslateService,
): void {
  messages.add({
    severity: 'success',
    summary: translate.instant('common.success'),
    detail: mesaj,
  });
}
