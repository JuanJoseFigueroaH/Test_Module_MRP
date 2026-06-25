import { Observable } from 'rxjs';
import { Product, CreateProductRequest } from '../models/product.model';

export abstract class ProductPort {
  abstract getAll(): Observable<Product[]>;
  abstract getById(id: number): Observable<Product>;
  abstract create(request: CreateProductRequest): Observable<Product>;
  abstract delete(id: number): Observable<void>;
}
