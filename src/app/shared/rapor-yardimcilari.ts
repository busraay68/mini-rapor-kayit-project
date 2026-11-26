import { HttpErrorResponse } from '@angular/common/http';
import { AbstractControl, ValidationErrors } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { Durum } from '../rapor-kayit-api.service';

export const DURUM_ETIKETLERI: Record<Durum, string> = {
  KAYITLI: 'Kayıtlı',
  CEVAPLANDI: 'Cevaplandı',
  IPTAL: 'İptal Edildi',
  TAHAKKUK_KESILDI: 'Tahakkuk Kesildi',
};

export function tcknDogrula(control: AbstractControl): ValidationErrors | null {
  const deger: string = control.value ?? '';
  if (!deger) return null;
  if (!/^[1-9]\d{10}$/.test(deger)) return { tckn: true };

  const sayilar = Array.from(deger, Number);
  const tek = sayilar[0] + sayilar[2] + sayilar[4] + sayilar[6] + sayilar[8];
  const cift = sayilar[1] + sayilar[3] + sayilar[5] + sayilar[7];
  const onuncu = (((tek * 7 - cift) % 10) + 10) % 10;
  const son = sayilar.slice(0, 10).reduce((a, b) => a + b, 0) % 10;
  return sayilar[9] === onuncu && sayilar[10] === son ? null : { tckn: true };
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

export function alanHatasi(control: AbstractControl, varsayilan: string): string {
  if (!control.touched && !control.dirty) return '';
  if (control.getError('server')) return String(control.getError('server'));
  if (control.hasError('required')) return varsayilan;
  if (control.hasError('tckn')) return 'Geçerli bir T.C. Kimlik Numarası giriniz.';
  if (control.hasError('pattern'))
    return varsayilan.includes('Vergi Kimlik No')
      ? 'Vergi Kimlik No 10 rakamdan oluşmalıdır.'
      : varsayilan;
  if (control.hasError('gecersizTarih')) return 'Geçerli bir tarih giriniz.';
  if (control.hasError('gelecekTarih')) return 'Tarih gelecekte olamaz.';
  if (control.hasError('tarihAraligi')) return 'Rapor tarihi düzenleme tarihinden sonra olamaz.';
  if (control.hasError('minTarih')) return 'Cevap tarihi rapor tarihinden önce olamaz.';
  if (control.hasError('maxlength')) return 'İzin verilen karakter sayısı aşıldı.';
  return control.invalid ? varsayilan : '';
}

export interface ApiProblem {
  type?: string;
  title?: string;
  status?: number;
  detail?: string;
  instance?: string;
  kod?: string;
  alanHatalari?: Record<string, string>;
  mesaj?: string;
  message?: string;
}

function problemGovdesi(error: HttpErrorResponse): ApiProblem {
  return error.error && typeof error.error === 'object' && !Array.isArray(error.error)
    ? (error.error as ApiProblem)
    : {};
}

export function apiHataMesaji(error: HttpErrorResponse): string {
  if (error.status === 0) return 'Sunucuya bağlanılamadı. Ağ bağlantınızı kontrol ediniz.';
  if (error.status === 401) return 'Oturum sona erdi. Yeniden giriş yapınız.';
  if (error.status === 403) return 'Bu işlemi yapmaya yetkiniz yok.';
  if (error.status >= 500)
    return 'Sunucuda beklenmeyen bir hata oluştu. Daha sonra tekrar deneyiniz.';
  const body = problemGovdesi(error);
  const detail = body.detail ?? body.mesaj ?? body.message;
  if (typeof detail === 'string' && detail.trim()) return detail;
  if (error.status === 404) return 'İstenen kayıt bulunamadı.';
  if (error.status === 409) return 'İşlem mevcut kayıt durumu ile çakışıyor.';
  if (error.status === 400) return 'Gönderilen bilgileri kontrol ediniz.';
  return `İşlem başarısız (HTTP ${error.status}).`;
}

const ALAN_ESLEMESI: Record<string, string> = {
  duzenlemeTarihiBaslangic: 'baslangicTarihi',
  duzenlemeTarihiBitis: 'bitisTarihi',
};

export function sunucuAlanHatalari(form: AbstractControl, error: HttpErrorResponse): boolean {
  const alanlar = problemGovdesi(error).alanHatalari;
  if (!alanlar || typeof alanlar !== 'object' || Array.isArray(alanlar)) return false;
  let bulundu = false;
  for (const [alan, mesaj] of Object.entries(alanlar)) {
    if (typeof mesaj !== 'string' || !mesaj.trim()) continue;
    const kontrol = form.get(ALAN_ESLEMESI[alan] ?? alan);
    if (!kontrol) continue;
    kontrol.setErrors({ ...kontrol.errors, server: mesaj });
    kontrol.markAsTouched();
    bulundu = true;
  }
  return bulundu;
}

export function islemHatasi(
  messages: MessageService,
  error: HttpErrorResponse,
  form?: AbstractControl,
): void {
  if (form && sunucuAlanHatalari(form, error)) return;
  messages.add({ severity: 'error', summary: 'Hata', detail: apiHataMesaji(error) });
}

export function basariMesaji(messages: MessageService, mesaj: string): void {
  messages.add({ severity: 'success', summary: 'İşlem Başarılı', detail: mesaj });
}
