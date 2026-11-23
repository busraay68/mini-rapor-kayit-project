import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'rapor-kayit-islemleri/sorgula' },
  {
    path: 'giris',
    title: 'Giriş',
    loadComponent: () => import('./giris/giris').then((m) => m.GirisComponent),
  },
  {
    path: 'rapor-kayit-islemleri',
    title: 'Rapor Kayıt İşlemleri',
    loadComponent: () =>
      import('./rapor-kayit-islemleri/rapor-kayit-islemleri').then(
        (m) => m.RaporKayitIslemleriComponent,
      ),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'sorgula' },
      {
        path: 'sorgula',
        title: 'Rapor Sorgula',
        loadComponent: () =>
          import('./rapor-kayit-islemleri/sorgula/sorgula').then((m) => m.SorgulaComponent),
      },
      {
        path: 'ekle',
        title: 'Rapor Ekle',
        loadComponent: () =>
          import('./rapor-kayit-islemleri/ekle/ekle').then((m) => m.EkleComponent),
      },
      {
        path: 'guncelle/:id',
        title: 'Rapor Güncelle',
        loadComponent: () =>
          import('./rapor-kayit-islemleri/guncelle/guncelle').then((m) => m.GuncelleComponent),
      },
      {
        path: 'goruntule/:id',
        title: 'Rapor Görüntüle',
        loadComponent: () =>
          import('./rapor-kayit-islemleri/goruntule/goruntule').then((m) => m.GoruntuleComponent),
      },
      {
        path: 'cevap/:id',
        title: 'Cevap Kaydı',
        loadComponent: () =>
          import('./rapor-kayit-islemleri/cevap-kaydi/cevap-kaydi').then(
            (m) => m.CevapKaydiComponent,
          ),
      },
    ],
  },
  { path: '**', redirectTo: 'rapor-kayit-islemleri/sorgula' },
];
