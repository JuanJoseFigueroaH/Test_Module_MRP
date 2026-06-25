import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CardComponent } from '../../atoms/card/card.component';
import { ButtonComponent } from '../../atoms/button/button.component';
import { InputComponent } from '../../atoms/input/input.component';
import { ModalComponent } from '../../molecules/modal/modal.component';
import { ConfirmDialogComponent } from '../../molecules/confirm-dialog/confirm-dialog.component';
import { ProductPort } from '../../../domain/ports/product.port';
import { BomPort } from '../../../domain/ports/bom.port';
import { Product } from '../../../domain/models/product.model';
import { BomItem } from '../../../domain/models/bom-item.model';
import { NotificationService } from '../../../infrastructure/services/notification.service';

@Component({
  selector: 'app-bom',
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
  templateUrl: './bom.component.html',
  styleUrl: './bom.component.css'
})
export class BomComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private productPort = inject(ProductPort);
  private bomPort = inject(BomPort);
  private notificationService = inject(NotificationService);
  private fb = inject(FormBuilder);

  productId = signal<number>(0);
  product = signal<Product | null>(null);
  bomItems = signal<BomItem[]>([]);
  isModalOpen = signal(false);
  isAdding = signal(false);
  isDeleteDialogOpen = signal(false);
  itemToDelete = signal<BomItem | null>(null);
  
  materialForm: FormGroup = this.fb.group({
    material: ['', [Validators.required, Validators.minLength(2)]],
    quantity: [null, [Validators.required, Validators.min(1)]]
  });

  ngOnInit(): void {
    this.productId.set(Number(this.route.snapshot.paramMap.get('id')));
    this.loadProduct();
    this.loadBomItems();
  }

  loadProduct(): void {
    this.productPort.getById(this.productId()).subscribe({
      next: (product) => this.product.set(product),
      error: () => {}
    });
  }

  loadBomItems(): void {
    this.bomPort.getByProductId(this.productId()).subscribe({
      next: (items) => this.bomItems.set(items),
      error: () => {}
    });
  }

  openAddMaterialModal(): void {
    this.isModalOpen.set(true);
    this.materialForm.reset();
  }

  closeModal(): void {
    this.isModalOpen.set(false);
    this.materialForm.reset();
  }

  addMaterial(): void {
    if (this.materialForm.invalid) {
      this.materialForm.markAllAsTouched();
      return;
    }

    this.isAdding.set(true);
    const { material, quantity } = this.materialForm.value;
    this.bomPort.addMaterial(this.productId(), { material, quantity }).subscribe({
      next: () => {
        this.notificationService.success('Material agregado correctamente');
        this.loadBomItems();
        this.closeModal();
        this.isAdding.set(false);
      },
      error: () => {
        this.notificationService.error('Error al agregar el material');
        this.isAdding.set(false);
      }
    });
  }

  openDeleteDialog(item: BomItem): void {
    this.itemToDelete.set(item);
    this.isDeleteDialogOpen.set(true);
  }

  closeDeleteDialog(): void {
    this.isDeleteDialogOpen.set(false);
    this.itemToDelete.set(null);
  }

  confirmDelete(): void {
    const item = this.itemToDelete();
    if (!item) return;

    this.bomPort.delete(this.productId(), item.id).subscribe({
      next: () => {
        this.notificationService.success(`Material "${item.material}" eliminado correctamente`);
        this.loadBomItems();
        this.closeDeleteDialog();
      },
      error: () => {
        this.notificationService.error('Error al eliminar el material');
        this.closeDeleteDialog();
      }
    });
  }

  deleteBomItem(item: BomItem): void {
    this.openDeleteDialog(item);
  }

  get f() {
    return this.materialForm.controls;
  }
}
