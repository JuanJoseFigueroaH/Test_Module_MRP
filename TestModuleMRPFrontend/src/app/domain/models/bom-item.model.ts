export interface BomItem {
  id: number;
  productId: number;
  material: string;
  quantity: number;
}

export interface AddMaterialRequest {
  material: string;
  quantity: number;
}
