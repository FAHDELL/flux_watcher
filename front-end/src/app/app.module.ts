import { APP_INITIALIZER, NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { NgChartsModule } from 'ng2-charts';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { IndicateursTableComponent } from './components/indicateurs-table/indicateurs-table.component';
import { SidebarComponent } from './components/sidebar/sidebar.component';
import { HeaderComponent } from './components/header/header.component';
import { StatsCardComponent } from './components/stats-card/stats-card.component';
import { FichierTraitementService } from './services/fichier-traitement.service';

import { KeycloakAngularModule, KeycloakService } from 'keycloak-angular';
import { PageNotFoundComponent } from './components/page-not-found/page-not-found.component'; // ✅ Importer le module ici

export function initializeKeycloak(keycloak: KeycloakService) {
  return () =>
    keycloak.init({
      config: {
        url: 'http://localhost:8080',
        realm: 'exia-realms',
        clientId: 'exia-indicateur-app-angular',
      },
      initOptions: {
        onLoad: 'check-sso',
        checkLoginIframe: true,
        silentCheckSsoRedirectUri:
          window.location.origin + '/assets/silent-check-sso.html',
      },
    });
}

@NgModule({
  declarations: [
    AppComponent,
    DashboardComponent,
    IndicateursTableComponent,
    SidebarComponent,
    HeaderComponent,
    StatsCardComponent,
    PageNotFoundComponent,
  ],
  imports: [
    BrowserModule,
    BrowserAnimationsModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule,
    AppRoutingModule,
    NgChartsModule,
    KeycloakAngularModule, // ✅ Ajouter ce module ici
  ],
  providers: [
    FichierTraitementService,
    KeycloakService, // ✅ Ajouter le service ici
    {
      provide: APP_INITIALIZER,
      deps: [KeycloakService],
      useFactory: initializeKeycloak,
      multi: true,
    },
  ],
  bootstrap: [AppComponent],
})
export class AppModule {}
