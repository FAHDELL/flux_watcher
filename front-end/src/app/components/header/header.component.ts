import { Component, Input, OnInit } from '@angular/core';
import { KeycloakService } from 'keycloak-angular';
import { KeycloakProfile } from 'keycloak-js';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrl: './header.component.css',
})
export class HeaderComponent implements OnInit {
  @Input() title: string = '';
  @Input() loading: boolean = false;
  @Input() onRefresh: () => void = () => {};

  showUserMenu = false;

  public profile?: KeycloakProfile;

  constructor(public keycloakService: KeycloakService) {}

  async ngOnInit(): Promise<void> {
    try {
      const loggedIn = await this.keycloakService.isLoggedIn();
      if (loggedIn) {
        this.profile = await this.keycloakService.loadUserProfile();
      }
    } catch (error) {
      console.error('Erreur de chargement du profil Keycloak :', error);
    }
  }

  toggleUserMenu(): void {
    this.showUserMenu = !this.showUserMenu;
  }

  async login() {
    await this.keycloakService.login({
      redirectUri: window.location.origin,
    });
  }

  logout() {
    this.keycloakService.logout(window.location.origin);
  }
}
