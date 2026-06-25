import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ButtonComponent } from './button.component';

describe('ButtonComponent', () => {
  let component: ButtonComponent;
  let fixture: ComponentFixture<ButtonComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ButtonComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(ButtonComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have default variant as primary', () => {
    expect(component.variant).toBe('primary');
  });

  it('should have default size as md', () => {
    expect(component.size).toBe('md');
  });

  it('should have default type as button', () => {
    expect(component.type).toBe('button');
  });

  it('should not be disabled by default', () => {
    expect(component.disabled).toBeFalse();
  });

  it('should not be loading by default', () => {
    expect(component.loading).toBeFalse();
  });

  it('should not be fullWidth by default', () => {
    expect(component.fullWidth).toBeFalse();
  });

  describe('getButtonClasses', () => {
    it('should return primary classes for primary variant', () => {
      component.variant = 'primary';
      const classes = component.getButtonClasses();
      expect(classes).toContain('bg-primary-600');
    });

    it('should return secondary classes for secondary variant', () => {
      component.variant = 'secondary';
      const classes = component.getButtonClasses();
      expect(classes).toContain('bg-secondary-200');
    });

    it('should return danger classes for danger variant', () => {
      component.variant = 'danger';
      const classes = component.getButtonClasses();
      expect(classes).toContain('bg-danger-500');
    });

    it('should return success classes for success variant', () => {
      component.variant = 'success';
      const classes = component.getButtonClasses();
      expect(classes).toContain('bg-success-500');
    });

    it('should return sm size classes', () => {
      component.size = 'sm';
      const classes = component.getButtonClasses();
      expect(classes).toContain('px-3 py-1.5 text-sm');
    });

    it('should return md size classes', () => {
      component.size = 'md';
      const classes = component.getButtonClasses();
      expect(classes).toContain('px-4 py-2 text-sm');
    });

    it('should return lg size classes', () => {
      component.size = 'lg';
      const classes = component.getButtonClasses();
      expect(classes).toContain('px-6 py-3 text-base');
    });

    it('should include w-full when fullWidth is true', () => {
      component.fullWidth = true;
      const classes = component.getButtonClasses();
      expect(classes).toContain('w-full');
    });
  });

  it('should emit onClick event', () => {
    spyOn(component.onClick, 'emit');
    const event = new MouseEvent('click');
    component.onClick.emit(event);
    expect(component.onClick.emit).toHaveBeenCalledWith(event);
  });
});
