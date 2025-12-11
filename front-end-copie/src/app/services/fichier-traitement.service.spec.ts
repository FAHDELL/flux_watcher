import { TestBed } from '@angular/core/testing';

import { FichierTraitementService } from './fichier-traitement.service';

describe('FichierTraitementService', () => {
  let service: FichierTraitementService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(FichierTraitementService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
