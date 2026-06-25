import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { BomItem, AddMaterialRequest } from '../../domain/models/bom-item.model';
import { BomPort } from '../../domain/ports/bom.port';

@Injectable({
  providedIn: 'root'
})
export class BomAdapter extends BomPort {
  private readonly apiUrl = `${environment.apiUrl}/api/products`;

  constructor(private http: HttpClient) {
    super();
  }

  getByProductId(productId: number): Observable<BomItem[]> {
    return this.http.get<BomItem[]>(`${this.apiUrl}/${productId}/materials`);
  }

  addMaterial(productId: number, request: AddMaterialRequest): Observable<BomItem> {
    return this.http.post<BomItem>(`${this.apiUrl}/${productId}/materials`, request);
  }

  delete(productId: number, bomItemId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${productId}/materials/${bomItemId}`);
  }
}
