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
  if (control.hasError('tckn')) return 'Geçerli bir T.C. Kimlik Numarası giriniz.';
  if (control.hasError('pattern')) return 'Vergi Kimlik No 10 rakamdan oluşmalıdır.';
  if (control.hasError('gecersizTarih')) return 'Geçerli bir tarih giriniz.';
  if (control.hasError('gelecekTarih')) return 'Tarih gelecekte olamaz.';
  if (control.hasError('tarihAraligi')) return 'Rapor tarihi düzenleme tarihinden sonra olamaz.';
  if (control.hasError('minTarih')) return 'Cevap tarihi rapor tarihinden önce olamaz.';
  if (control.hasError('maxlength')) return 'İzin verilen karakter sayısı aşıldı.';
  return control.invalid ? varsayilan : '';
}

export function sunucuAlanHatalari(form: AbstractControl, error: HttpErrorResponse): boolean {
  const alanlar: unknown = error.error?.alanHatalari;
  if (!alanlar || typeof alanlar !== 'object' || Array.isArray(alanlar)) return false;
  let bulundu = false;
  for (const [alan, mesaj] of Object.entries(alanlar)) {
    const isim =
      alan === 'duzenlemeTarihiBaslangic'
        ? 'baslangicTarihi'
        : alan === 'duzenlemeTarihiBitis'
          ? 'bitisTarihi'
          : alan;
    const kontrol = form.get(isim);
    if (!kontrol) continue;
    kontrol.setErrors({ ...kontrol.errors, server: String(mesaj) });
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
  const mesaj =
    error.status === 0
      ? 'Sunucuya bağlanılamadı.'
      : error.status === 401
        ? 'Oturum sona erdi. Yeniden giriş yapınız.'
        : error.error?.detail ||
          error.error?.mesaj ||
          error.error?.message ||
          `İşlem başarısız (HTTP ${error.status}).`;
  messages.add({ severity: 'error', summary: 'Hata', detail: String(mesaj) });
}

export function basariMesaji(messages: MessageService, mesaj: string): void {
  messages.add({ severity: 'success', summary: 'İşlem Başarılı', detail: mesaj });
}
