import { Observable } from 'rxjs';
import { Operator } from '../models/operator.model';

export abstract class OperatorPort {
  abstract getAll(): Observable<Operator[]>;
}
