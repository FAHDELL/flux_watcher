import { Component, OnInit } from '@angular/core';
import { KeycloakService } from 'keycloak-angular';
import { KeycloakProfile } from 'keycloak-js';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent implements OnInit {
  title = 'indicateur-dashboard';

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

  // async login() {
  //   await this.keycloakService.login({
  //     redirectUri: window.location.origin,
  //   });
  // }
  // logout() {
  //   this.keycloakService.logout(window.location.origin);
  // }
}
