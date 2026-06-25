import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CardComponent } from '../../atoms/card/card.component';
import { ButtonComponent } from '../../atoms/button/button.component';
import { InputComponent } from '../../atoms/input/input.component';
import { ProductPort } from '../../../domain/ports/product.port';
import { ProductionPort } from '../../../domain/ports/production.port';
import { Product } from '../../../domain/models/product.model';
import { ProductionCalculation } from '../../../domain/models/production.model';
import { NotificationService } from '../../../infrastructure/services/notification.service';

@Component({
  selector: 'app-production',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, CardComponent, ButtonComponent, InputComponent],
  templateUrl: './production.component.html',
  styleUrl: './production.component.css'
})
export class ProductionComponent implements OnInit {
  private productPort = inject(ProductPort);
  private productionPort = inject(ProductionPort);
  private notificationService = inject(NotificationService);
  private fb = inject(FormBuilder);

  products = signal<Product[]>([]);
  isCalculating = signal(false);
  result = signal<ProductionCalculation | null>(null);

  productionForm: FormGroup = this.fb.group({
    productId: [null, [Validators.required]],
    quantity: [null, [Validators.required, Validators.min(1)]]
  });

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(): void {
    this.productPort.getAll().subscribe({
      next: (products) => this.products.set(products),
      error: () => {}
    });
  }

  calculate(): void {
    if (this.productionForm.invalid) {
      this.productionForm.markAllAsTouched();
      this.notificationService.warning('Por favor completa todos los campos requeridos');
      return;
    }

    this.isCalculating.set(true);
    const { productId, quantity } = this.productionForm.value;
    this.productionPort.calculate(productId, quantity).subscribe({
      next: (result) => {
        this.result.set(result);
        this.notificationService.success(`Cálculo completado: ${result.materials.length} materiales requeridos`);
        this.isCalculating.set(false);
      },
      error: () => {
        this.notificationService.error('Error al calcular los materiales. Verifica que el producto tenga materiales asignados.');
        this.isCalculating.set(false);
      }
    });
  }

  get f() {
    return this.productionForm.controls;
  }
}
