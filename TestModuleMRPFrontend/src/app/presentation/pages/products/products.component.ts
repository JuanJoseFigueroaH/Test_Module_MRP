import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CardComponent } from '../../atoms/card/card.component';
import { ButtonComponent } from '../../atoms/button/button.component';
import { InputComponent } from '../../atoms/input/input.component';
import { ModalComponent } from '../../molecules/modal/modal.component';
import { ConfirmDialogComponent } from '../../molecules/confirm-dialog/confirm-dialog.component';
import { ProductPort } from '../../../domain/ports/product.port';
import { Product } from '../../../domain/models/product.model';
import { NotificationService } from '../../../infrastructure/services/notification.service';

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [
    CommonModule, 
    RouterModule, 
    ReactiveFormsModule,
    CardComponent, 
    ButtonComponent, 
    InputComponent, 
    ModalComponent,
    ConfirmDialogComponent
  ],
  templateUrl: './products.component.html',
  styleUrl: './products.component.css'
})
export class ProductsComponent implements OnInit {
  private productPort = inject(ProductPort);
  private notificationService = inject(NotificationService);
  private fb = inject(FormBuilder);

  products = signal<Product[]>([]);
  isModalOpen = signal(false);
  isCreating = signal(false);
  isDeleteDialogOpen = signal(false);
  productToDelete = signal<Product | null>(null);
  
  productForm: FormGroup = this.fb.group({
    name: ['', [Validators.required, Validators.minLength(2)]]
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

  openCreateModal(): void {
    this.isModalOpen.set(true);
    this.productForm.reset();
  }

  closeModal(): void {
    this.isModalOpen.set(false);
    this.productForm.reset();
  }

  createProduct(): void {
    if (this.productForm.invalid) {
      this.productForm.markAllAsTouched();
      return;
    }

    this.isCreating.set(true);
    this.productPort.create({ name: this.productForm.value.name }).subscribe({
      next: () => {
        this.notificationService.success('Producto creado correctamente');
        this.loadProducts();
        this.closeModal();
        this.isCreating.set(false);
      },
      error: () => {
        this.notificationService.error('Error al crear el producto');
        this.isCreating.set(false);
      }
    });
  }

  openDeleteDialog(product: Product): void {
    this.productToDelete.set(product);
    this.isDeleteDialogOpen.set(true);
  }

  closeDeleteDialog(): void {
    this.isDeleteDialogOpen.set(false);
    this.productToDelete.set(null);
  }

  confirmDelete(): void {
    const product = this.productToDelete();
    if (!product) return;

    this.productPort.delete(product.id).subscribe({
      next: () => {
        this.notificationService.success(`Producto "${product.name}" eliminado correctamente`);
        this.loadProducts();
        this.closeDeleteDialog();
      },
      error: () => {
        this.notificationService.error('Error al eliminar el producto');
        this.closeDeleteDialog();
      }
    });
  }

  deleteProduct(product: Product): void {
    this.openDeleteDialog(product);
  }

  get f() {
    return this.productForm.controls;
  }
}
