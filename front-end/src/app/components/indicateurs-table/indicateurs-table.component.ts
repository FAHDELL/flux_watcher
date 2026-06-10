import { Component, OnInit, OnDestroy } from '@angular/core';
import { FichierTraitementService } from '../../services/fichier-traitement.service';
import { FichierTraitement } from '../../models/fichier-traitement';
import { interval, Subscription } from 'rxjs';

@Component({
  selector: 'app-indicateurs-table',
  templateUrl: './indicateurs-table.component.html',
  styleUrls: ['./indicateurs-table.component.css'],
})
export class IndicateursTableComponent implements OnInit, OnDestroy {
  loading = true;
  allIndicateurs: FichierTraitement[] = [];
  filteredIndicateurs: FichierTraitement[] = [];
  currentItems: FichierTraitement[] = [];

  // Filters
  searchTerm = '';
  filterProject = 'all';
  filterActivite = 'all';
  filterStatut = 'all';
  filterTypeTraitement = 'all';
  filterDateDebut = '';
  filterDateFin = '';

  // Pagination
  currentPage = 1;
  itemsPerPage = 20;
  totalPages = 1;

  private refreshSubscription?: Subscription;

  constructor(private service: FichierTraitementService) {}

  ngOnInit(): void {
    this.fetchData();
    this.refreshSubscription = interval(60000).subscribe(() =>
      this.fetchData()
    );
  }

  ngOnDestroy(): void {
    this.refreshSubscription?.unsubscribe();
  }

  fetchData(): void {
    this.loading = true;
    this.service.getAllIndicateurs().subscribe({
      next: (data) => {
        this.allIndicateurs = data;
        this.applyFilters();
        this.loading = false;
      },
      error: (error) => {
        console.error('Error fetching data:', error);
        this.loading = false;
      },
    });
  }

  applyFilters(): void {
    let filtered = [...this.allIndicateurs];

    // Search
    if (this.searchTerm) {
      const search = this.searchTerm.toLowerCase();
      filtered = filtered.filter(
        (item) =>
          item.nomFichier?.toLowerCase().includes(search) ||
          item.nomFlux?.toLowerCase().includes(search)
      );
    }

    // Project filter
    if (this.filterProject !== 'all') {
      filtered = filtered.filter((item) => item.project === this.filterProject);
    }

    // Activite filter
    if (this.filterActivite !== 'all') {
      filtered = filtered.filter(
        (item) =>
          item.activite?.toLowerCase() === this.filterActivite.toLowerCase()
      );
    }

    // Statut filter
    if (this.filterStatut !== 'all') {
      filtered = filtered.filter((item) => item.statut === this.filterStatut);
    }

    // Type traitement filter
    if (this.filterTypeTraitement !== 'all') {
      filtered = filtered.filter(
        (item) => item.typeTraitement === this.filterTypeTraitement
      );
    }

    // Date debut filter
    if (this.filterDateDebut) {
      const startDate = new Date(this.filterDateDebut);
      filtered = filtered.filter((item) => {
        const itemDate = new Date(item.dateTraitement);
        return itemDate >= startDate;
      });
    }

    // Date fin filter
    if (this.filterDateFin) {
      const endDate = new Date(this.filterDateFin);
      endDate.setHours(23, 59, 59, 999);
      filtered = filtered.filter((item) => {
        const itemDate = new Date(item.dateTraitement);
        return itemDate <= endDate;
      });
    }

    this.filteredIndicateurs = filtered;
    this.totalPages = Math.ceil(filtered.length / this.itemsPerPage);
    this.currentPage = 1;
    this.updateCurrentItems();
  }

  updateCurrentItems(): void {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    const endIndex = startIndex + this.itemsPerPage;
    this.currentItems = this.filteredIndicateurs.slice(startIndex, endIndex);
  }

  onSearchChange(): void {
    this.applyFilters();
  }

  onFilterChange(): void {
    this.applyFilters();
  }

  resetFilters(): void {
    this.searchTerm = '';
    this.filterProject = 'all';
    this.filterActivite = 'all';
    this.filterStatut = 'all';
    this.filterTypeTraitement = 'all';
    this.filterDateDebut = '';
    this.filterDateFin = '';
    this.applyFilters();
  }

  exportToCSV(): void {
    this.service.exportToCSV(this.filteredIndicateurs);
  }

  changePage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
      this.updateCurrentItems();
    }
  }

  changeItemsPerPage(): void {
    this.applyFilters();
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

  getTypeTraitementClass(type: string): string {
    return type === 'ALLER'
      ? 'bg-purple-500/10 text-purple-500'
      : 'bg-orange-500/10 text-orange-500';
  }

  get startIndex(): number {
    return (this.currentPage - 1) * this.itemsPerPage + 1;
  }

  get endIndex(): number {
    return Math.min(
      this.currentPage * this.itemsPerPage,
      this.filteredIndicateurs.length
    );
  }

  get pageNumbers(): number[] {
    const pages = [];
    const maxPages = Math.min(5, this.totalPages);
    for (let i = 1; i <= maxPages; i++) {
      pages.push(i);
    }
    return pages;
  }
}
