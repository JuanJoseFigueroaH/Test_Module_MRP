import { Component, computed } from '@angular/core';
import { Router, RouterOutlet, NavigationEnd } from '@angular/router';
import { CommonModule } from '@angular/common';
import { LayoutComponent } from './presentation/templates/layout/layout.component';
import { filter, map } from 'rxjs';
import { toSignal } from '@angular/core/rxjs-interop';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, LayoutComponent, CommonModule],
  template: `
    @if (showLayout()) {
      <app-layout>
        <router-outlet></router-outlet>
      </app-layout>
    } @else {
      <router-outlet></router-outlet>
    }
  `
})
export class AppComponent {
  title = 'QUANTA MRP - BOM Module';
  
  private currentUrl = toSignal(
    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd),
      map(event => (event as NavigationEnd).url)
    ),
    { initialValue: this.router.url }
  );

  showLayout = computed(() => {
    const url = this.currentUrl();
    return !url.includes('/login') && !url.includes('/register');
  });

  constructor(private router: Router) {}
}
