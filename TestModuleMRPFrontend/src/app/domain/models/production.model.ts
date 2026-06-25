export interface MaterialRequirement {
  material: string;
  required: number;
}

export interface ProductionCalculation {
  product: string;
  quantity: number;
  materials: MaterialRequirement[];
}
