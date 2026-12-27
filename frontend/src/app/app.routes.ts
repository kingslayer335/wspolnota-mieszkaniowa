import { Routes } from '@angular/router';
import { authGuard } from './login/auth/auth-guard';

import { LoginPage } from './login/login-page';
import { SettingsPage } from './main-layout/pages/settings/settings-page';
import {MainLayout} from '@main-layout//main-layout';
import {DashboardPage} from '@main-layout//pages/dashboard/dashboard-page';
import {IssuesPage} from '@main-layout//pages/issues/issues-page';
import {DocumentsPage} from '@main-layout//pages/documents/documents-page';
import {DocumentCard} from '@main-layout//pages/documents/components/document-card/document-card';
import {ApartmentsPage} from '@main-layout//pages/apartments/apartments-page';
import {ApartmentCard} from '@main-layout//pages/apartments/components/apartment-card/apartment-card';
import {UsersPage} from '@main-layout//pages/users/users-page';
import {UserCard} from '@main-layout//pages/users/components/user-card/user-card';
import {IssueCard} from '@main-layout//pages/issues/components/issue-card/issue-card';
import {PaymentsPage} from '@main-layout//pages/payments/payments-page';
import {NotificationsPage} from '@main-layout//pages/notifications/notifications-page';
import {adminGuard} from './login/auth/admin-guard';

export const routes: Routes = [
  { path: 'login', component: LoginPage },
  { path: '', component: MainLayout, canActivate: [authGuard],
    children: [
      { path: 'dashboard', component: DashboardPage, canActivate: [authGuard] },
      { path: 'settings', component: SettingsPage, canActivate: [authGuard] },
      { path: 'issues', component: IssuesPage, canActivate: [authGuard],
        children: [ { path: ':issueId', component: IssueCard } ] },
      { path: 'documents', component: DocumentsPage, canActivate: [authGuard],
        children: [ { path: ':documentId', component: DocumentCard } ] },
      { path: 'apartments', component: ApartmentsPage, canActivate: [authGuard],
        children: [ { path: ':apartmentId', component: ApartmentCard } ] },
      { path: 'users', component: UsersPage, canActivate: [authGuard, adminGuard],
        children: [ { path: ':userId', component: UserCard } ] },
      { path: 'payments', component: PaymentsPage, canActivate: [authGuard] },
      { path: 'notifications', component: NotificationsPage, canActivate: [authGuard] },
      { path: '**', redirectTo: 'dashboard' } ] },
  { path: '**', redirectTo: 'login' },
];
