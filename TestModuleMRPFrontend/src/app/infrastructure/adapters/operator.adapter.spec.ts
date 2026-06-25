import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { OperatorAdapter } from './operator.adapter';
import { environment } from '../../../environments/environment';

describe('OperatorAdapter', () => {
  let adapter: OperatorAdapter;
  let httpMock: HttpTestingController;
  const apiUrl = `${environment.apiUrl}/api/operators`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [OperatorAdapter]
    });

    adapter = TestBed.inject(OperatorAdapter);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(adapter).toBeTruthy();
  });

  describe('getAll', () => {
    it('should return all operators', () => {
      const mockOperators = [
        { id: 1, name: 'John Doe', email: 'john@example.com', phone: '123-456-7890' },
        { id: 2, name: 'Jane Smith', email: 'jane@example.com', phone: '098-765-4321' }
      ];

      adapter.getAll().subscribe(operators => {
        expect(operators.length).toBe(2);
        expect(operators).toEqual(mockOperators);
      });

      const req = httpMock.expectOne(apiUrl);
      expect(req.request.method).toBe('GET');
      req.flush(mockOperators);
    });

    it('should return empty array when no operators', () => {
      adapter.getAll().subscribe(operators => {
        expect(operators.length).toBe(0);
      });

      const req = httpMock.expectOne(apiUrl);
      req.flush([]);
    });
  });
});
