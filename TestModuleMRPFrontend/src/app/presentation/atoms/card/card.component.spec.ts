import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CardComponent } from './card.component';

describe('CardComponent', () => {
  let component: CardComponent;
  let fixture: ComponentFixture<CardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CardComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(CardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have empty title by default', () => {
    expect(component.title).toBe('');
  });

  it('should have empty subtitle by default', () => {
    expect(component.subtitle).toBe('');
  });

  it('should have default padding of 6', () => {
    expect(component.padding).toBe('6');
  });

  it('should accept title input', () => {
    component.title = 'Test Title';
    expect(component.title).toBe('Test Title');
  });

  it('should accept subtitle input', () => {
    component.subtitle = 'Test Subtitle';
    expect(component.subtitle).toBe('Test Subtitle');
  });

  it('should accept padding input', () => {
    component.padding = '4';
    expect(component.padding).toBe('4');
  });
});
