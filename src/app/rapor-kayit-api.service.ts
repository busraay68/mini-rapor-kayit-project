import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type Durum = 'KAYITLI' | 'CEVAPLANDI' | 'IPTAL' | 'TAHAKKUK_KESILDI';
export interface Referans {
  id: string;
  kod: string;
  ad: string;
}
export interface CevapKaydi {
  id?: string;
  cevapNumarasi: string;
  cevapTarihi: string;
  sonuc: string;
}
export interface RaporKaydi {
  id: string;
  raporKayitNo: string;
  vergiKimlikNo: string | null;
  tcKimlikNo: string | null;
  unvan: string;
  duzenlemeTarihi: string;
  raporTarihi: string | null;
  raporNumarasi: string | null;
  tahakkukFisNo: string | null;
  durum: Durum;
  aciklama: string | null;
  vergiKodu: string | null;
  vergiAdi: string | null;
  anaRaporTuruAdi: string;
  raporTuruAdi: string;
  cevapKayit?: CevapKaydi | null;
}
export interface Sayfa<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}
export interface RaporSorguKriterleri {
  raporKayitNo?: string;
  vergiKimlikNo?: string;
  tcKimlikNo?: string;
  duzenlemeTarihiBaslangic?: string;
  duzenlemeTarihiBitis?: string;
  anaRaporTuruId?: string;
  raporTuruId?: string;
  durum?: Durum | '';
}
export interface YeniRapor {
  vergiKimlikNo: string | null;
  tcKimlikNo: string | null;
  unvan: string;
  vergiKoduId: string;
  anaRaporTuruId: string;
  raporTuruId: string;
  duzenlemeTarihi: string;
  raporTarihi: string | null;
  raporNumarasi: string | null;
  aciklama: string | null;
}
export interface RaporGuncelleme {
  vergiKimlikNo: string | null;
  tcKimlikNo: string | null;
  unvan: string;
  vergiKoduId: string;
  anaRaporTuruId: string;
  raporTuruId: string;
  duzenlemeTarihi: string;
  raporTarihi: string;
  raporNumarasi: string;
  aciklama: string | null;
}

export interface TahakkukSonucu {
  raporKayitId: string;
  tahakkukFisNo: string;
  durum: Durum;
  mesaj: string;
}
export interface KimlikBilgisi {
  unvan: string;
  vergiKimlikNo?: string | null;
  tcKimlikNo?: string | null;
}
export interface GirisYanit {
  id: string;
  kullaniciKodu: string;
}

@Injectable({ providedIn: 'root' })
export class RaporKayitApiService {
  private readonly http = inject(HttpClient);
  private readonly api = 'http://localhost:8080/api';

  giris(request: { kullaniciKodu: string; sifre: string }): Observable<GirisYanit> {
    return this.http.post<GirisYanit>(`${this.api}/oturum/giris`, request);
  }

  oturum(): Observable<GirisYanit> {
    return this.http.get<GirisYanit>(`${this.api}/oturum/ben`);
  }

  cikis(): Observable<void> {
    return this.http.post<void>(`${this.api}/oturum/cikis`, {});
  }

  sorgula(kriter: RaporSorguKriterleri, page: number, size: number): Observable<Sayfa<RaporKaydi>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', 'duzenlemeTarihi,desc');
    Object.entries(kriter).forEach(([alan, deger]) => {
      if (deger !== null && deger !== undefined && String(deger).trim() !== '') {
        params = params.set(alan, String(deger).trim());
      }
    });
    return this.http.get<Sayfa<RaporKaydi>>(`${this.api}/raporlar/sorgula`, { params });
  }

  ekle(request: YeniRapor): Observable<RaporKaydi> {
    return this.http.post<RaporKaydi>(`${this.api}/raporlar`, request);
  }

  goruntule(id: string): Observable<RaporKaydi> {
    return this.http.get<RaporKaydi>(`${this.api}/raporlar/${id}`);
  }

  guncelle(id: string, request: RaporGuncelleme): Observable<RaporKaydi> {
    return this.http.put<RaporKaydi>(`${this.api}/raporlar/${id}`, request);
  }

  cevapKaydet(id: string, request: CevapKaydi): Observable<CevapKaydi> {
    return this.http.post<CevapKaydi>(`${this.api}/raporlar/${id}/cevap`, request);
  }

  iptalEt(id: string): Observable<void> {
    return this.http.patch<void>(`${this.api}/raporlar/${id}/iptal`, {});
  }

  tahakkukKes(id: string): Observable<TahakkukSonucu> {
    return this.http.post<TahakkukSonucu>(`${this.api}/raporlar/${id}/tahakkuk`, {});
  }

  kimlikBul(kriter: { vergiKimlikNo?: string; tcKimlikNo?: string }): Observable<KimlikBilgisi> {
    let params = new HttpParams();
    if (kriter.vergiKimlikNo) params = params.set('vergiKimlikNo', kriter.vergiKimlikNo);
    if (kriter.tcKimlikNo) params = params.set('tcKimlikNo', kriter.tcKimlikNo);
    // Backend ApiConstants.KIMLIK = '/kimlik' (tekil).
    return this.http.get<KimlikBilgisi>(`${this.api}/kimlik/sorgula`, { params });
  }

  anaTurler(): Observable<Referans[]> {
    return this.http.get<Referans[]>(`${this.api}/referans/ana-rapor-turleri`);
  }

  raporTurleri(anaTurId: string): Observable<Referans[]> {
    return this.http.get<Referans[]>(
      `${this.api}/referans/ana-rapor-turleri/${anaTurId}/rapor-turleri`,
    );
  }

  vergiKodlari(): Observable<Referans[]> {
    return this.http.get<Referans[]>(`${this.api}/referans/vergi-kodlari`);
  }
}
