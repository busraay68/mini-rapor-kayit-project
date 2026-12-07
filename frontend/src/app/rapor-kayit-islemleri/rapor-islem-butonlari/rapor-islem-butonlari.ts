import { TranslatePipe } from '@ngx-translate/core';
import { Component, input, output } from '@angular/core';
import { RaporKaydi } from '../../rapor-kayit-api.service';
import { ButtonModule } from 'primeng/button';
export type RaporIslem = 'ekle' | 'tahakkuk' | 'cevap' | 'guncelle' | 'iptal' | 'goruntule';
@Component({
  selector: 'app-rapor-islem-butonlari',
  standalone: true,
  templateUrl: './rapor-islem-butonlari.html',
  imports: [TranslatePipe, ButtonModule],
})
export class RaporIslemButonlariComponent {
  readonly kayit = input<RaporKaydi | null>(null);
  readonly yukleniyor = input(false);
  readonly islem = output<RaporIslem>();
  get kayitli(): boolean {
    return this.kayit()?.durum === 'KAYITLI';
  }
  get cevapUygun(): boolean {
    return (
      this.kayitli &&
      !this.kayit()?.cevapKayit &&
      this.kayit()?.anaRaporTuruAdi?.toLocaleLowerCase('tr-TR') === 'teftiş raporu'
    );
  }
  get tahakkukUygun(): boolean {
    return this.kayitli && !this.kayit()?.tahakkukFisNo;
  }
}
