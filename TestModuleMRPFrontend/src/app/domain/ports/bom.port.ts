import { Observable } from 'rxjs';
import { BomItem, AddMaterialRequest } from '../models/bom-item.model';

export abstract class BomPort {
  abstract getByProductId(productId: number): Observable<BomItem[]>;
  abstract addMaterial(productId: number, request: AddMaterialRequest): Observable<BomItem>;
  abstract delete(productId: number, bomItemId: number): Observable<void>;
}
