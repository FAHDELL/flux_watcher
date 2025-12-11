import { Component, OnInit, OnDestroy, ViewChild } from '@angular/core';
import { FichierTraitementService } from '../../services/fichier-traitement.service';
import {
  GlobalStats,
  HourlyData,
  ProjectStats,
  FichierTraitement,
} from '../../models/fichier-traitement';
import { interval, Subscription } from 'rxjs';
import { ChartConfiguration, ChartType } from 'chart.js';
import { BaseChartDirective } from 'ng2-charts';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css'],
})
export class DashboardComponent implements OnInit, OnDestroy {
  loading = true;
  stats: GlobalStats | null = null;
  hourlyData: HourlyData[] = [];
  projectStats: ProjectStats[] = [];
  recentFiles: FichierTraitement[] = [];
  selectedProject = 'all';
  selectedActivite = 'all';

  // 🔥 FLAGS POUR FORCER LE RE-RENDER DES CHARTS
  public showLineChart = false;
  public showBarChart = false;

  @ViewChild('lineChart') lineChart?: BaseChartDirective;
  @ViewChild('barChart') barChart?: BaseChartDirective;

  private refreshSubscription?: Subscription;

  // ==================== LINE CHART - ÉVOLUTION HORAIRE ====================
  public lineChartData: ChartConfiguration['data'] = {
    datasets: [
      {
        data: [],
        label: 'Nombre de Fichiers',
        borderColor: '#3b82f6',
        backgroundColor: 'rgba(59, 130, 246, 0.1)',
        fill: true,
        tension: 0.4,
        pointRadius: 4,
        pointHoverRadius: 6,
      },
      {
        data: [],
        label: 'Quantité Reçue',
        borderColor: '#10b981',
        backgroundColor: 'rgba(16, 185, 129, 0.1)',
        fill: true,
        tension: 0.4,
        pointRadius: 4,
        pointHoverRadius: 6,
      },
      {
        data: [],
        label: 'Quantité Envoyée',
        borderColor: '#f59e0b',
        backgroundColor: 'rgba(245, 158, 11, 0.1)',
        fill: true,
        tension: 0.4,
        pointRadius: 4,
        pointHoverRadius: 6,
      },
    ],
    labels: [],
  };

  public lineChartOptions: ChartConfiguration['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        display: true,
        position: 'bottom',
        labels: {
          color: '#9ca3af',
          font: { size: 12 },
          usePointStyle: true,
          padding: 20,
        },
      },
      tooltip: {
        backgroundColor: '#1f2937',
        titleColor: '#ffffff',
        bodyColor: '#d1d5db',
        borderColor: '#374151',
        borderWidth: 1,
        padding: 12,
        displayColors: true,
      },
    },
    scales: {
      x: {
        grid: {
          color: '#374151',
          display: false,
        },
        ticks: {
          color: '#9ca3af',
          font: { size: 11 },
        },
        border: {
          display: false,
        },
      },
      y: {
        grid: {
          color: '#374151',
          display: true,
        },
        ticks: {
          color: '#9ca3af',
          font: { size: 11 },
        },
        beginAtZero: true,
        border: {
          display: false,
        },
      },
    },
  };

  public lineChartType: ChartType = 'line';

  // ==================== BAR CHART - STATISTIQUES PAR PROJET ====================
  public barChartData: ChartConfiguration['data'] = {
    datasets: [
      {
        data: [],
        label: 'Fichiers Traités',
        backgroundColor: '#3b82f6',
        borderColor: '#2563eb',
        borderWidth: 1,
        borderRadius: 6,
      },
      {
        data: [],
        label: 'Quantité Reçue',
        backgroundColor: '#10b981',
        borderColor: '#059669',
        borderWidth: 1,
        borderRadius: 6,
      },
      {
        data: [],
        label: 'Quantité Envoyée',
        backgroundColor: '#f59e0b',
        borderColor: '#d97706',
        borderWidth: 1,
        borderRadius: 6,
      },
    ],
    labels: [],
  };

  public barChartOptions: ChartConfiguration['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        display: true,
        position: 'bottom',
        labels: {
          color: '#9ca3af',
          font: { size: 12 },
          usePointStyle: true,
          padding: 20,
        },
      },
      tooltip: {
        backgroundColor: '#1f2937',
        titleColor: '#ffffff',
        bodyColor: '#d1d5db',
        borderColor: '#374151',
        borderWidth: 1,
        padding: 12,
        displayColors: true,
      },
    },
    scales: {
      x: {
        grid: {
          display: false,
        },
        ticks: {
          color: '#9ca3af',
          font: { size: 12, weight: 'bold' },
        },
        border: {
          display: false,
        },
      },
      y: {
        grid: {
          color: '#374151',
          display: true,
        },
        ticks: {
          color: '#9ca3af',
          font: { size: 11 },
        },
        beginAtZero: true,
        border: {
          display: false,
        },
      },
    },
  };

  public barChartType: ChartType = 'bar';

  // Icons paths
  icons = {
    database:
      'M4 7v10c0 2.21 3.582 4 8 4s8-1.79 8-4V7M4 7c0 2.21 3.582 4 8 4s8-1.79 8-4M4 7c0-2.21 3.582-4 8-4s8 1.79 8 4m0 5c0 2.21-3.582 4-8 4s-8-1.79-8-4',
    trending: 'M13 7h8m0 0v8m0-8l-8 8-4-4-6 6',
    check: 'M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z',
    activity:
      'M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z',
  };

  constructor(private service: FichierTraitementService) {}

  ngOnInit(): void {
    this.fetchData();
    // Auto-refresh every 60 seconds
    this.refreshSubscription = interval(60000).subscribe(() =>
      this.fetchData()
    );
  }

  ngOnDestroy(): void {
    this.refreshSubscription?.unsubscribe();
  }

  fetchData(): void {
    this.loading = true;

    Promise.all([
      this.service.getGlobalStatsToday().toPromise(),
      this.service.getHourlyEvolutionToday().toPromise(),
      this.service.getStatsByProjectToday().toPromise(),
      this.service.getTodayFiles().toPromise(),
    ])
      .then(([stats, hourly, projects, files]) => {
        this.stats = stats || null;
        this.hourlyData = hourly?.data || [];
        this.projectStats = projects?.data || [];
        this.recentFiles = (files || []).slice(0, 10);

        // ==================== METTRE À JOUR LES GRAPHIQUES ====================
        this.updateLineChart();
        this.updateBarChart();

        // 🔥 FORCER LE RE-RENDER DES CHARTS
        this.reRenderCharts();

        this.loading = false;
      })
      .catch((error) => {
        console.error('Error fetching data:', error);
        this.loading = false;
      });
  }

  // 🔥 MÉTHODE POUR FORCER LE RE-RENDER
  reRenderCharts(): void {
    // Masquer les charts
    this.showLineChart = false;
    this.showBarChart = false;

    // Attendre un tick, puis les réafficher
    setTimeout(() => {
      this.showLineChart = true;
      this.showBarChart = true;
    }, 10);
  }

  // ==================== MISE À JOUR LINE CHART ====================
  updateLineChart(): void {
    const labels =
      this.hourlyData?.length > 0
        ? this.hourlyData.map((h) => h.heure + 'h')
        : ['0h', '6h', '12h', '18h', '24h'];

    const fichiersData =
      this.hourlyData?.length > 0
        ? this.hourlyData.map((h) => h.nombreFichiers)
        : [0, 0, 0, 0, 0];

    const recueData =
      this.hourlyData?.length > 0
        ? this.hourlyData.map((h) => h.totalRecue)
        : [0, 0, 0, 0, 0];

    // const envoyeeData = this.hourlyData?.length > 0
    //   ? this.hourlyData.map((h) => h.totalEnvoyee)
    //   : [0, 0, 0, 0, 0];

    // Recréer complètement les données
    this.lineChartData = {
      labels: labels,
      datasets: [
        {
          data: fichiersData,
          label: 'Nombre de Fichiers',
          borderColor: '#3b82f6',
          backgroundColor: 'rgba(59, 130, 246, 0.1)',
          fill: true,
          tension: 0.4,
          pointRadius: 4,
          pointHoverRadius: 6,
        },
        {
          data: recueData,
          label: 'Quantité Reçue',
          borderColor: '#10b981',
          backgroundColor: 'rgba(16, 185, 129, 0.1)',
          fill: true,
          tension: 0.4,
          pointRadius: 4,
          pointHoverRadius: 6,
        },
        // {
        //   data: envoyeeData,
        //   label: 'Quantité Envoyée',
        //   borderColor: '#f59e0b',
        //   backgroundColor: 'rgba(245, 158, 11, 0.1)',
        //   fill: true,
        //   tension: 0.4,
        //   pointRadius: 4,
        //   pointHoverRadius: 6,
        // },
      ],
    };
  }

  // ==================== MISE À JOUR BAR CHART ====================
  updateBarChart(): void {
    const labels =
      this.projectStats?.length > 0
        ? this.projectStats.map((p) => p.cle)
        : ['AWB', 'BKS'];

    const fichiersData =
      this.projectStats?.length > 0
        ? this.projectStats.map((p) => p.nombreFichiers)
        : [0, 0];

    const recueData =
      this.projectStats?.length > 0
        ? this.projectStats.map((p) => p.totalRecue)
        : [0, 0];

    const envoyeeData =
      this.projectStats?.length > 0
        ? this.projectStats.map((p) => p.totalEnvoyee)
        : [0, 0];

    // Recréer complètement les données
    this.barChartData = {
      labels: labels,
      datasets: [
        {
          data: fichiersData,
          label: 'Fichiers Traités',
          backgroundColor: '#3b82f6',
          borderColor: '#2563eb',
          borderWidth: 1,
          borderRadius: 6,
        },
        {
          data: recueData,
          label: 'Quantité Reçue',
          backgroundColor: '#10b981',
          borderColor: '#059669',
          borderWidth: 1,
          borderRadius: 6,
        },
        {
          data: envoyeeData,
          label: 'Quantité Envoyée',
          backgroundColor: '#f59e0b',
          borderColor: '#d97706',
          borderWidth: 1,
          borderRadius: 6,
        },
      ],
    };
  }

  getStatusClass(statut: string): string {
    const statusMap: { [key: string]: string } = {
      TRAITE: 'bg-green-500/10 text-green-500',
      ENVOYE: 'bg-blue-500/10 text-blue-500',
      ERREUR: 'bg-red-500/10 text-red-500',
      EN_ATTENTE: 'bg-yellow-500/10 text-yellow-500',
    };
    return statusMap[statut] || 'bg-gray-500/10 text-gray-500';
  }
}
