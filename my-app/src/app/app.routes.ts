import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import {BienvenidaComponent} from "./Vistas/bienvenida/bienvenida.component";
import { HttpClientModule } from '@angular/common/http'; // Asegúrate de importar esto
import {RegistroCComponent} from "./Vistas/registro/registro-c/registro-c.component";
import {InicioCComponent} from "./Vistas/inicio/inicio-c/inicio-c.component";
import {InicioAComponent} from "./Vistas/inicio/inicio-a/inicio-a.component";
import {SidenavCComponent} from "./Vistas/sidenav/sidenav-c/sidenav-c.component";
import {SidenavAComponent} from "./Vistas/sidenav/sidenav-a/sidenav-a.component";
import {ReportesAComponent} from "./Vistas/administrador/reportes-a/reportes-a.component";
import {AgregarDispComponent} from './Vistas/administrador/agregar-disp/agregar-disp.component';
import {DashboardComponent} from './Vistas/administrador/dashboard/dashboard.component';
import {GestionDistribuidoresComponent} from './Vistas/administrador/gestion-distribuidores/gestion-distribuidores.component';
import {GestionTipoComponent} from './Vistas/administrador/gestion-tipo/gestion-tipo.component';
import {GeneralCComponent} from './Vistas/cliente/general-c/general-c.component';
import {GestionPerfilComponent} from './Vistas/cliente/gestion-perfil/gestion-perfil.component';
import {ReportesCComponent} from './Vistas/cliente/reportes-c/reportes-c.component';
import {TiendaComponent} from './Vistas/cliente/tienda/tienda.component';
import {CarritoComponent} from './Vistas/cliente/tienda/carrito/carrito.component';
import {GestionTiendaComponent} from './Vistas/administrador/gestion-tienda/gestion-tienda.component';

export const routes: Routes = [
  { path: '', component: BienvenidaComponent},
  { path: 'inicio-C/tipo1', component: InicioCComponent, data: { tipoUsuario: '1'} },
  { path: 'inicio-A/tipo2', component: InicioAComponent, data: { tipoUsuario: '2'} },
  { path: 'registro-C/tipo1', component: RegistroCComponent, data: { tipoRUsuario: '1'} },
  { path: '', redirectTo: 'bienvenida', pathMatch: 'full' },
  { path: 'carrito', component: CarritoComponent},
  { path: 'sidenavC', component: SidenavCComponent,
    children: [
      { path: 'general-c', component: GeneralCComponent},
      { path: 'gestion-perfil', component: GestionPerfilComponent},
      { path: 'reportes-c', component: ReportesCComponent},
      { path: 'tienda', component: TiendaComponent},
    ]
  },
  { path: 'sidenavA', component: SidenavAComponent,
    children: [
      { path: 'agregar-disp', component: AgregarDispComponent},
      { path: 'dashboard', component: DashboardComponent},
      { path: 'gestion-distribuidores', component: GestionDistribuidoresComponent},
      { path: 'gestion-tipo', component: GestionTipoComponent},
      { path: 'gestion-tienda', component: GestionTiendaComponent},
      { path: 'reportes-a', component: ReportesAComponent},
    ]
  },
];

@NgModule({
  imports: [RouterModule.forRoot(routes), HttpClientModule ],
  exports: [RouterModule]
})
export class AppRoutingModule { }
