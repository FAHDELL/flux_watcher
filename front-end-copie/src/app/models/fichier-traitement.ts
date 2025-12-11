export interface FichierTraitement {
  id: number;
  project: string;
  activite: string;
  typeTraitement: string;
  typeFlux: string;
  nomFlux: string;
  nomFichier: string;
  heureReception?: string;
  heureIntegration?: string;
  heureFinTraitement?: string;
  qteRecue?: number;
  qteEnvoyee?: number;
  dateTraitement: Date;
  dateSeule: Date;
  statut: string;
}

export interface GlobalStats {
  nombreFichiers: number;
  totalRecue: number;
  totalEnvoyee: number;
  nombreFlux: number;
  nombreActivites: number;
}

export interface HourlyData {
  heure: number;
  nombreFichiers: number;
  totalRecue: number;
}

export interface ProjectStats {
  cle: string;
  nombreFichiers: number;
  totalRecue: number;
  totalEnvoyee: number;
}
