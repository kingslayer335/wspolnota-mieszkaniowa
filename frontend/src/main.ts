import { bootstrapApplication } from '@angular/platform-browser';
import {routes} from './app/app.routes';
import {provideRouter} from '@angular/router';
import {provideHttpClient, withInterceptors} from '@angular/common/http';
import {registerLocaleData} from '@angular/common';
import localePl from '@angular/common/locales/pl';
import {LOCALE_ID} from '@angular/core';
import {AppComponent} from './app/app';

import {authInterceptor} from './app/login/auth/auth-interceptor';

registerLocaleData(localePl);

bootstrapApplication(AppComponent, {
  providers: [
    { provide: LOCALE_ID, useValue: 'pl' },
    provideRouter(routes),
    provideHttpClient(
      withInterceptors([authInterceptor])
    ),
  ],
}).catch(err => console.error(err));
