package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.controller.*;
import org.springframework.hateoas.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;

public class Enlaces {
    public static <T> CollectionModel<EntityModel<T>> lista(java.util.List<T> datos,
            java.util.function.Function<T,EntityModel<T>> convertir) {
        String url = ServletUriComponentsBuilder.fromCurrentRequest().build(true).toUriString();
        return CollectionModel.of(datos.stream().map(convertir).toList(), Link.of(url).withSelfRel());
    }

    public static EntityModel<Cita> modelo(Cita x) {
        var base = linkTo(CitaController.class);
        var m = EntityModel.of(x, base.slash(x.getId()).withSelfRel(), linkTo(CitaController.class).withRel("coleccion"));
        if (x.getVeterinario() != null) m.add(linkTo(UsuarioController.class).slash(x.getVeterinario().getId()).withRel("veterinario"));
        if (x.getMascota() != null) m.add(linkTo(MascotaController.class).slash(x.getMascota().getId()).withRel("mascota"));
        if (x.getMascota() != null) m.add(linkTo(ExpedienteMedicoController.class).slash("mascota").slash(x.getMascota().getId()).withRel("expedientes"));
        return m;
    }

    public static EntityModel<ExpedienteMedico> modelo(ExpedienteMedico x) {
        var base = linkTo(ExpedienteMedicoController.class);
        var m = EntityModel.of(x, base.slash(x.getId()).withSelfRel(), linkTo(ExpedienteMedicoController.class).withRel("coleccion"));
        if (x.getVeterinario() != null) m.add(linkTo(UsuarioController.class).slash(x.getVeterinario().getId()).withRel("veterinario"));
        if (x.getMascota() != null) m.add(linkTo(MascotaController.class).slash(x.getMascota().getId()).withRel("mascota"));
        if (x.getMascota() != null) m.add(linkTo(CitaController.class).slash("mascota").slash(x.getMascota().getId()).withRel("citas"));
        return m;
    }

    public static EntityModel<Mascota> modelo(Mascota x) {
        var base = linkTo(MascotaController.class);
        var m = EntityModel.of(x, base.slash(x.getId()).withSelfRel(), linkTo(MascotaController.class).withRel("coleccion"));
        if (x.getPropietario() != null) m.add(linkTo(UsuarioController.class).slash(x.getPropietario().getId()).withRel("propietario"));
        m.add(linkTo(CitaController.class).slash("mascota").slash(x.getId()).withRel("citas"));
        m.add(linkTo(ExpedienteMedicoController.class).slash("mascota").slash(x.getId()).withRel("expedientes"));
        return m;
    }

    public static EntityModel<Notificacion> modelo(Notificacion x) {
        var base = linkTo(NotificacionController.class);
        var m = EntityModel.of(x, base.slash(x.getId()).withSelfRel(), linkTo(NotificacionController.class).withRel("coleccion"));
        if (x.getUsuario() != null) m.add(linkTo(UsuarioController.class).slash(x.getUsuario().getId()).withRel("usuario"));
        return m;
    }

    public static EntityModel<Producto> modelo(Producto x) {
        var base = linkTo(ProductoController.class);
        var m = EntityModel.of(x, base.slash(x.getId()).withSelfRel(), linkTo(ProductoController.class).withRel("coleccion"));
        return m;
    }

    public static EntityModel<Recompensa> modelo(Recompensa x) {
        var base = linkTo(RecompensaController.class);
        var m = EntityModel.of(x, base.slash(x.getId()).withSelfRel(), linkTo(RecompensaController.class).withRel("coleccion"));
        if (x.getUsuario() != null) m.add(linkTo(UsuarioController.class).slash(x.getUsuario().getId()).withRel("usuario"));
        return m;
    }

    public static EntityModel<Usuario> modelo(Usuario x) {
        var base = linkTo(UsuarioController.class);
        var m = EntityModel.of(x, base.slash(x.getId()).withSelfRel(), linkTo(UsuarioController.class).withRel("coleccion"));
        m.add(linkTo(VentaController.class).slash("usuario").slash(x.getId()).withRel("ventas"));
        m.add(linkTo(RecompensaController.class).slash("usuario").slash(x.getId()).withRel("recompensas"));
        m.add(linkTo(MascotaController.class).slash("propietario").slash(x.getId()).withRel("mascotas"));
        m.add(linkTo(NotificacionController.class).slash("usuario").slash(x.getId()).withRel("notificaciones"));
        return m;
    }

    public static EntityModel<Venta> modelo(Venta x) {
        var base = linkTo(VentaController.class);
        var m = EntityModel.of(x, base.slash(x.getId()).withSelfRel(), linkTo(VentaController.class).withRel("coleccion"));
        if (x.getUsuario() != null) m.add(linkTo(UsuarioController.class).slash(x.getUsuario().getId()).withRel("usuario"));
        x.getProductos().forEach(p -> m.add(linkTo(ProductoController.class).slash(p.getId()).withRel("producto")));
        return m;
    }
}
