import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CardComponent } from '../../atoms/card/card.component';
import { OperatorPort } from '../../../domain/ports/operator.port';
import { Operator } from '../../../domain/models/operator.model';
import { NotificationService } from '../../../infrastructure/services/notification.service';

@Component({
  selector: 'app-operators',
  standalone: true,
  imports: [CommonModule, CardComponent],
  templateUrl: './operators.component.html',
  styleUrl: './operators.component.css'
})
export class OperatorsComponent implements OnInit {
  private operatorPort = inject(OperatorPort);
  private notificationService = inject(NotificationService);

  operators = signal<Operator[]>([]);
  isLoading = signal(true);
  error = signal<string | null>(null);

  ngOnInit(): void {
    this.loadOperators();
  }

  loadOperators(): void {
    this.isLoading.set(true);
    this.error.set(null);

    this.operatorPort.getAll().subscribe({
      next: (operators) => {
        this.operators.set(operators);
        this.isLoading.set(false);
        if (operators.length > 0) {
          this.notificationService.success(`${operators.length} operadores cargados correctamente`);
        }
      },
      error: () => {
        this.error.set('Error al cargar operadores desde la API externa');
        this.notificationService.error('No se pudo conectar con la API de operadores. Intenta de nuevo más tarde.');
        this.isLoading.set(false);
      }
    });
  }

  getInitials(name: string): string {
    return name
      .split(' ')
      .map(n => n[0])
      .join('')
      .substring(0, 2)
      .toUpperCase();
  }
}
