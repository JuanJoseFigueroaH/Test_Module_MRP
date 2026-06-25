import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ProductionAdapter } from './production.adapter';
import { environment } from '../../../environments/environment';

describe('ProductionAdapter', () => {
  let adapter: ProductionAdapter;
  let httpMock: HttpTestingController;
  const apiUrl = `${environment.apiUrl}/api/production`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ProductionAdapter]
    });

    adapter = TestBed.inject(ProductionAdapter);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(adapter).toBeTruthy();
  });

  describe('calculate', () => {
    it('should calculate production requirements', () => {
      const mockResult = {
        product: 'Test Product',
        quantity: 100,
        materials: [
          { material: 'Material 1', required: 500 },
          { material: 'Material 2', required: 1000 }
        ]
      };

      adapter.calculate(1, 100).subscribe(result => {
        expect(result).toEqual(mockResult);
        expect(result.materials.length).toBe(2);
      });

      const req = httpMock.expectOne(`${apiUrl}/calculate?productId=1&quantity=100`);
      expect(req.request.method).toBe('GET');
      req.flush(mockResult);
    });

    it('should handle empty materials list', () => {
      const mockResult = {
        product: 'Test Product',
        quantity: 50,
        materials: []
      };

      adapter.calculate(2, 50).subscribe(result => {
        expect(result.materials.length).toBe(0);
      });

      const req = httpMock.expectOne(`${apiUrl}/calculate?productId=2&quantity=50`);
      req.flush(mockResult);
    });
  });
});
