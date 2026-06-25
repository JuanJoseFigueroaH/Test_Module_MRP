import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ProductionCalculation } from '../../domain/models/production.model';
import { ProductionPort } from '../../domain/ports/production.port';

@Injectable({
  providedIn: 'root'
})
export class ProductionAdapter extends ProductionPort {
  private readonly apiUrl = `${environment.apiUrl}/api/production`;

  constructor(private http: HttpClient) {
    super();
  }

  calculate(productId: number, quantity: number): Observable<ProductionCalculation> {
    return this.http.get<ProductionCalculation>(
      `${this.apiUrl}/calculate?productId=${productId}&quantity=${quantity}`
    );
  }
}
