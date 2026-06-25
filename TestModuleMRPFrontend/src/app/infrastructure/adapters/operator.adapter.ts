import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Operator } from '../../domain/models/operator.model';
import { OperatorPort } from '../../domain/ports/operator.port';

@Injectable({
  providedIn: 'root'
})
export class OperatorAdapter extends OperatorPort {
  private readonly apiUrl = `${environment.apiUrl}/api/operators`;

  constructor(private http: HttpClient) {
    super();
  }

  getAll(): Observable<Operator[]> {
    return this.http.get<Operator[]>(this.apiUrl);
  }
}
