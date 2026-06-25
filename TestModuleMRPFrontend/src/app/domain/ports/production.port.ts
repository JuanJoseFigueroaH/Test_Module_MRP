import { Observable } from 'rxjs';
import { ProductionCalculation } from '../models/production.model';

export abstract class ProductionPort {
  abstract calculate(productId: number, quantity: number): Observable<ProductionCalculation>;
}
