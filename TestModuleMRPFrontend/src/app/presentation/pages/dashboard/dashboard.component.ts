import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CardComponent } from '../../atoms/card/card.component';
import { ProductPort } from '../../../domain/ports/product.port';
import { OperatorPort } from '../../../domain/ports/operator.port';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, CardComponent],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  private productPort = inject(ProductPort);
  private operatorPort = inject(OperatorPort);

  productCount = signal(0);
  operatorCount = signal(0);

  totalItems = computed(() => this.productCount() + this.operatorCount());

  ngOnInit(): void {
    this.loadCounts();
  }

  private loadCounts(): void {
    this.productPort.getAll().subscribe({
      next: (products) => this.productCount.set(products.length),
      error: () => this.productCount.set(0)
    });

    this.operatorPort.getAll().subscribe({
      next: (operators) => this.operatorCount.set(operators.length),
      error: () => this.operatorCount.set(0)
    });
  }
}
