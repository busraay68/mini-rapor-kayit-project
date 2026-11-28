import { registerLocaleData } from '@angular/common';
import localeTr from '@angular/common/locales/tr';
import { ApplicationConfig, inject, provideAppInitializer } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { provideTranslateService, TranslateService } from '@ngx-translate/core';
import { provideTranslateHttpLoader } from '@ngx-translate/http-loader';
import { providePrimeNG, PrimeNG } from 'primeng/config';
import Aura from '@primeng/themes/aura';
import { routes } from './app.routes';
import { sessionInterceptor } from './session.interceptor';

registerLocaleData(localeTr);

export const appConfig: ApplicationConfig = {
  providers: [
    provideHttpClient(withInterceptors([sessionInterceptor])),
    provideRouter(routes),
    providePrimeNG({ theme: { preset: Aura } }),
    provideTranslateService({
      loader: provideTranslateHttpLoader({ prefix: 'i18n/', suffix: '.json', failOnError: true }),
      fallbackLang: 'tr',
      lang: 'tr',
    }),
    provideAppInitializer(async () => {
      const translate = inject(TranslateService);
      const primeng = inject(PrimeNG);
      const dil =
        typeof localStorage !== 'undefined' && localStorage.getItem('rapor-language') === 'en'
          ? 'en'
          : 'tr';
      translate.addLangs(['tr', 'en']);
      await firstValueFrom(translate.use(dil));
      primeng.setTranslation(
        translate.instant('primeng') as Parameters<PrimeNG['setTranslation']>[0],
      );
      if (typeof document !== 'undefined') document.documentElement.lang = dil;
    }),
  ],
};
