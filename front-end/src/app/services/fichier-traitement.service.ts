import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { tap } from 'rxjs/operators';
import {
  FichierTraitement,
  GlobalStats,
  HourlyData,
  ProjectStats,
} from '../models/fichier-traitement';
//import { FichierTraitement, GlobalStats, HourlyData, ProjectStats } from '../models/fichier-traitement.model';

@Injectable({
  providedIn: 'root',
})
export class FichierTraitementService {
  private apiUrl = 'http://localhost:8787';
  private lastUpdateSubject = new BehaviorSubject<Date>(new Date());
  public lastUpdate$ = this.lastUpdateSubject.asObservable();

  constructor(private http: HttpClient) {}

  // ==================== GET ALL ====================
  getAllIndicateurs(): Observable<FichierTraitement[]> {
    return this.http
      .get<FichierTraitement[]>(`${this.apiUrl}/ListIndicateur`)
      .pipe(tap(() => this.lastUpdateSubject.next(new Date())));
  }

  // ==================== STATS ====================
  getGlobalStatsToday(): Observable<GlobalStats> {
    return this.http.get<GlobalStats>(`${this.apiUrl}/stats/global-today`);
  }

  getHourlyEvolutionToday(): Observable<{ data: HourlyData[] }> {
    return this.http.get<{ data: HourlyData[] }>(
      `${this.apiUrl}/hourly-evolution-today`
    );
  }

  getStatsByProjectToday(): Observable<{ data: ProjectStats[] }> {
    return this.http.get<{ data: ProjectStats[] }>(
      `${this.apiUrl}/stats/by-project-today`
    );
  }

  getStatsByActiviteToday(): Observable<{ data: any[] }> {
    return this.http.get<{ data: any[] }>(
      `${this.apiUrl}/stats/by-activite-today`
    );
  }

  getStatsByFluxToday(): Observable<{ data: any[] }> {
    return this.http.get<{ data: any[] }>(`${this.apiUrl}/stats/by-flux-today`);
  }

  // ==================== TODAY FILES ====================
  getTodayFiles(): Observable<FichierTraitement[]> {
    return this.http.get<FichierTraitement[]>(`${this.apiUrl}/today`);
  }

  // ==================== FILTERS ====================
  findByProject(project: string): Observable<FichierTraitement[]> {
    return this.http.get<FichierTraitement[]>(
      `${this.apiUrl}/by-project/${project}`
    );
  }

  findByActivite(activite: string): Observable<FichierTraitement[]> {
    return this.http.get<FichierTraitement[]>(
      `${this.apiUrl}/by-activite/${activite}`
    );
  }

  findByStatut(statut: string): Observable<FichierTraitement[]> {
    return this.http.get<FichierTraitement[]>(
      `${this.apiUrl}/by-statut/${statut}`
    );
  }

  findByDate(date: string): Observable<FichierTraitement[]> {
    return this.http.get<FichierTraitement[]>(`${this.apiUrl}/by-date/${date}`);
  }

  findByDateRange(
    dateDebut: string,
    dateFin: string
  ): Observable<FichierTraitement[]> {
    const params = new HttpParams()
      .set('dateDebut', dateDebut)
      .set('dateFin', dateFin);
    return this.http.get<FichierTraitement[]>(`${this.apiUrl}/between-dates`, {
      params,
    });
  }

  // ==================== PAGINATION ====================
  getAllPageable(page: number, size: number): Observable<any> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.http.get<any>(`${this.apiUrl}/pageable/all`, { params });
  }

  // ==================== EXPORT ====================
  exportToCSV(data: FichierTraitement[]): void {
    const headers = [
      'Date',
      'Project',
      'Activité',
      'Type Traitement',
      'Type Flux',
      'Flux',
      'Fichier',
      'Statut',
      'Qté Reçue',
      'Qté Envoyée',
      'H.Réception',
      'H.Intégration',
      'H.Fin',
    ];

    const rows = data.map((item) => [
      new Date(item.dateTraitement).toLocaleString(),
      item.project,
      item.activite,
      item.typeTraitement,
      item.typeFlux,
      item.nomFlux,
      item.nomFichier,
      item.statut,
      item.qteRecue || 0,
      item.qteEnvoyee || 0,
      item.heureReception || '-',
      item.heureIntegration || '-',
      item.heureFinTraitement || '-',
    ]);

    // ✅ CORRECTION : Utiliser point-virgule au lieu de virgule
    const csvContent = [headers, ...rows]
      .map(
        (row) =>
          row
            .map((cell) => {
              // Échapper les guillemets doubles et entourer de guillemets
              const cellStr = String(cell).replace(/"/g, '""');
              return `"${cellStr}"`;
            })
            .join(';') // ⬅️ CHANGÉ : virgule → point-virgule
      )
      .join('\n');

    // ✅ CORRECTION : Ajouter le BOM UTF-8 pour Excel
    const BOM = '\uFEFF';
    const blob = new Blob([BOM + csvContent], {
      type: 'text/csv;charset=utf-8;',
    });

    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);

    link.setAttribute('href', url);
    link.setAttribute(
      'download',
      `indicateurs_${new Date().toISOString().slice(0, 10)}.csv`
    );
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);

    // Nettoyer l'URL
    URL.revokeObjectURL(url);
  }
}
