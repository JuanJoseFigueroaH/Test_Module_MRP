import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ModalComponent } from './modal.component';

describe('ModalComponent', () => {
  let component: ModalComponent;
  let fixture: ComponentFixture<ModalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModalComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(ModalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should be closed by default', () => {
    expect(component.isOpen).toBeFalse();
  });

  it('should have empty title by default', () => {
    expect(component.title).toBe('');
  });

  it('should accept isOpen input', () => {
    component.isOpen = true;
    expect(component.isOpen).toBeTrue();
  });

  it('should accept title input', () => {
    component.title = 'Test Modal';
    expect(component.title).toBe('Test Modal');
  });

  describe('onBackdropClick', () => {
    it('should emit close when clicking on backdrop', () => {
      spyOn(component.close, 'emit');
      
      const mockElement = document.createElement('div');
      mockElement.classList.add('fixed');
      const event = new MouseEvent('click');
      Object.defineProperty(event, 'target', { value: mockElement });
      
      component.onBackdropClick(event);
      
      expect(component.close.emit).toHaveBeenCalled();
    });

    it('should not emit close when clicking on modal content', () => {
      spyOn(component.close, 'emit');
      
      const mockElement = document.createElement('div');
      mockElement.classList.add('modal-content');
      const event = new MouseEvent('click');
      Object.defineProperty(event, 'target', { value: mockElement });
      
      component.onBackdropClick(event);
      
      expect(component.close.emit).not.toHaveBeenCalled();
    });
  });
});
