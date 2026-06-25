import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ProductAdapter } from './product.adapter';
import { environment } from '../../../environments/environment';

describe('ProductAdapter', () => {
  let adapter: ProductAdapter;
  let httpMock: HttpTestingController;
  const apiUrl = `${environment.apiUrl}/api/products`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ProductAdapter]
    });

    adapter = TestBed.inject(ProductAdapter);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(adapter).toBeTruthy();
  });

  describe('getAll', () => {
    it('should return all products', () => {
      const mockProducts = [
        { id: 1, name: 'Product 1', createdAt: '2024-01-01' },
        { id: 2, name: 'Product 2', createdAt: '2024-01-02' }
      ];

      adapter.getAll().subscribe(products => {
        expect(products.length).toBe(2);
        expect(products).toEqual(mockProducts);
      });

      const req = httpMock.expectOne(apiUrl);
      expect(req.request.method).toBe('GET');
      req.flush(mockProducts);
    });

    it('should return empty array when no products', () => {
      adapter.getAll().subscribe(products => {
        expect(products.length).toBe(0);
      });

      const req = httpMock.expectOne(apiUrl);
      req.flush([]);
    });
  });

  describe('getById', () => {
    it('should return a product by id', () => {
      const mockProduct = { id: 1, name: 'Product 1', createdAt: '2024-01-01' };

      adapter.getById(1).subscribe(product => {
        expect(product).toEqual(mockProduct);
      });

      const req = httpMock.expectOne(`${apiUrl}/1`);
      expect(req.request.method).toBe('GET');
      req.flush(mockProduct);
    });
  });

  describe('create', () => {
    it('should create a new product', () => {
      const newProduct = { name: 'New Product' };
      const createdProduct = { id: 1, name: 'New Product', createdAt: '2024-01-01' };

      adapter.create(newProduct).subscribe(product => {
        expect(product).toEqual(createdProduct);
      });

      const req = httpMock.expectOne(apiUrl);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(newProduct);
      req.flush(createdProduct);
    });
  });

  describe('delete', () => {
    it('should delete a product', () => {
      adapter.delete(1).subscribe();

      const req = httpMock.expectOne(`${apiUrl}/1`);
      expect(req.request.method).toBe('DELETE');
      req.flush(null);
    });
  });
});
