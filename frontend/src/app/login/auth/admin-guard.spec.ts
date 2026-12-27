import {TestBed} from '@angular/core/testing';
import {ActivatedRouteSnapshot, provideRouter, Router, RouterStateSnapshot} from '@angular/router';
import {AuthService} from '@services/auth';
import {adminGuard} from './admin-guard';

describe('adminGuard', () => {
  const runGuard = (isAdmin: boolean) => {
    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: AuthService, useValue: { isAdmin: () => isAdmin } }]
    });
    return TestBed.runInInjectionContext(() => adminGuard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot));
  };

  it('wpuszcza admina', () => {
    expect(runGuard(true)).toBe(true);
  });

  it('odsyła lokatora na pulpit', () => {
    expect(runGuard(false)).toEqual(TestBed.inject(Router).parseUrl('/dashboard'));
  });
});
