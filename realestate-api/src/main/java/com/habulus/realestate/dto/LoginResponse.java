package com.habulus.realestate.dto;

import com.habulus.realestate.entity.Role;
public record LoginResponse(  String token,
                              Long userId,
                              String name,
                              Role role) {
}
