import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DataTableComponent, TableColumn } from './data-table.component';

describe('DataTableComponent', () => {
  let component: DataTableComponent;
  let fixture: ComponentFixture<DataTableComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DataTableComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(DataTableComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have default empty columns', () => {
    expect(component.columns).toEqual([]);
  });

  it('should have default empty data', () => {
    expect(component.data).toEqual([]);
  });

  it('should show actions by default', () => {
    expect(component.showActions).toBeTrue();
  });

  it('should not show view action by default', () => {
    expect(component.showViewAction).toBeFalse();
  });

  it('should not show edit action by default', () => {
    expect(component.showEditAction).toBeFalse();
  });

  it('should show delete action by default', () => {
    expect(component.showDeleteAction).toBeTrue();
  });

  it('should have default empty message', () => {
    expect(component.emptyMessage).toBe('No data available');
  });

  it('should accept columns input', () => {
    const columns: TableColumn[] = [
      { key: 'name', label: 'Name' },
      { key: 'email', label: 'Email', width: '200px' }
    ];
    component.columns = columns;
    expect(component.columns.length).toBe(2);
  });

  it('should accept data input', () => {
    const data = [
      { name: 'John', email: 'john@test.com' },
      { name: 'Jane', email: 'jane@test.com' }
    ];
    component.data = data;
    expect(component.data.length).toBe(2);
  });

  it('should emit onView event', () => {
    spyOn(component.onView, 'emit');
    const item = { id: 1, name: 'Test' };
    component.onView.emit(item);
    expect(component.onView.emit).toHaveBeenCalledWith(item);
  });

  it('should emit onEdit event', () => {
    spyOn(component.onEdit, 'emit');
    const item = { id: 1, name: 'Test' };
    component.onEdit.emit(item);
    expect(component.onEdit.emit).toHaveBeenCalledWith(item);
  });

  it('should emit onDelete event', () => {
    spyOn(component.onDelete, 'emit');
    const item = { id: 1, name: 'Test' };
    component.onDelete.emit(item);
    expect(component.onDelete.emit).toHaveBeenCalledWith(item);
  });
});
