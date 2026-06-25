import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';

export interface TableColumn {
  key: string;
  label: string;
  width?: string;
}

@Component({
  selector: 'app-data-table',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './data-table.component.html',
  styleUrl: './data-table.component.css'
})
export class DataTableComponent {
  @Input() columns: TableColumn[] = [];
  @Input() data: Record<string, unknown>[] = [];
  @Input() showActions = true;
  @Input() showViewAction = false;
  @Input() showEditAction = false;
  @Input() showDeleteAction = true;
  @Input() emptyMessage = 'No data available';

  @Output() onView = new EventEmitter<Record<string, unknown>>();
  @Output() onEdit = new EventEmitter<Record<string, unknown>>();
  @Output() onDelete = new EventEmitter<Record<string, unknown>>();
}
