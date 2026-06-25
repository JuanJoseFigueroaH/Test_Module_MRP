import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { BomAdapter } from './bom.adapter';
import { environment } from '../../../environments/environment';

describe('BomAdapter', () => {
  let adapter: BomAdapter;
  let httpMock: HttpTestingController;
  const apiUrl = `${environment.apiUrl}/api/products`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [BomAdapter]
    });

    adapter = TestBed.inject(BomAdapter);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(adapter).toBeTruthy();
  });

  describe('getByProductId', () => {
    it('should return BOM items for a product', () => {
      const mockItems = [
        { id: 1, productId: 1, material: 'Material 1', quantity: 10 },
        { id: 2, productId: 1, material: 'Material 2', quantity: 20 }
      ];

      adapter.getByProductId(1).subscribe(items => {
        expect(items.length).toBe(2);
        expect(items).toEqual(mockItems);
      });

      const req = httpMock.expectOne(`${apiUrl}/1/materials`);
      expect(req.request.method).toBe('GET');
      req.flush(mockItems);
    });

    it('should return empty array when no BOM items', () => {
      adapter.getByProductId(1).subscribe(items => {
        expect(items.length).toBe(0);
      });

      const req = httpMock.expectOne(`${apiUrl}/1/materials`);
      req.flush([]);
    });
  });

  describe('addMaterial', () => {
    it('should add a material to a product', () => {
      const request = { material: 'New Material', quantity: 15 };
      const createdItem = { id: 1, productId: 1, material: 'New Material', quantity: 15 };

      adapter.addMaterial(1, request).subscribe(item => {
        expect(item).toEqual(createdItem);
      });

      const req = httpMock.expectOne(`${apiUrl}/1/materials`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(request);
      req.flush(createdItem);
    });
  });

  describe('delete', () => {
    it('should delete a BOM item', () => {
      adapter.delete(1, 5).subscribe();

      const req = httpMock.expectOne(`${apiUrl}/1/materials/5`);
      expect(req.request.method).toBe('DELETE');
      req.flush(null);
    });
  });
});
