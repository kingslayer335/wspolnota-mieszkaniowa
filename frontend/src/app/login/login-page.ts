import { Component } from '@angular/core';
import {CommonModule} from '@angular/common';
import {LoginMenu} from './components/login-menu/login-menu';

@Component({
  selector: 'app-login',
  imports: [CommonModule, LoginMenu],
  templateUrl: './login-page.html',
  standalone: true
})
export class LoginPage {
  currentYear = new Date().getFullYear();
}
