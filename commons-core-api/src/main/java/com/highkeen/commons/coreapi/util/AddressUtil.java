package com.highkeen.commons.coreapi.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.highkeen.commons.api.v1.dto.AddressDto;
import com.highkeen.commons.coreapi.domain.api.model.Address;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class AddressUtil {

	public static AddressDto domainApiToDto(Address address) {
		if (log.isInfoEnabled()) {
			log.info("domainApiToDto Start {} " ,address);
		}

		AddressDto addressDto = AddressDto.builder().id(address.getId()).addressDetails(address.getAddressDetails())
				.addressType(address.getAddressType()).build();

		if (log.isInfoEnabled()) {
			log.info("domainApiToDto End");
		}

		return addressDto;
	}

	public static Address dtoToDomainApi(AddressDto addressDto) {
		if (log.isInfoEnabled()) {
			log.info("dtoToDomainApi Start {} " ,addressDto);
		}
		
		Address address = Address.builder().id(addressDto.getId()).addressDetails(addressDto.getAddressDetails())
				.addressType(addressDto.getAddressType()).build();
		
		if (log.isInfoEnabled()) {
			log.info("dtoToDomainApi End");
		}
		
		return address;
	}

	public static List<AddressDto> domainApisToDtos(List<Address> addresses) {
		if (log.isInfoEnabled()) {
			log.info("dtoToDomainApi Start {} " ,addresses);
		}
		
		List<AddressDto> addressDtos = Optional.ofNullable(addresses).filter(List::isEmpty)
				.map(a -> a.stream().map(AddressUtil::domainApiToDto).collect(Collectors.toList()))
				.orElseGet(ArrayList::new);
		
		if (log.isInfoEnabled()) {
			log.info("dtoToDomainApi End");
		}
		
		return addressDtos;
	}

	public static List<Address> dtosToDomainApis(List<AddressDto> addressesDtos) {
		if (log.isInfoEnabled()) {
			log.info("dtosToDomainApis {}" , addressesDtos);
		}

		List<Address> addresses = new ArrayList<>();

		if (Objects.nonNull(addressesDtos)) {
			for (AddressDto addressDto : addressesDtos) {

				addresses.add(dtoToDomainApi(addressDto));
			}
		}

		return addresses;

		/*
		 * return Optional .ofNullable(addressesDtos) .filter(List::isEmpty) .map(a->
		 * a.stream().map(AddressUtil::dtoToDomainApi).collect(Collectors.toList()))
		 * .orElseGet(ArrayList::new);
		 */

	}

}
