package apap.ti._5.tour_package_2306219575_be.restservice;

import java.util.List;

import apap.ti._5.tour_package_2306219575_be.model.Role;

public interface RoleRestService {
    List<Role> getAllRoles();
    Role getRoleByRoleName(String name);
}
