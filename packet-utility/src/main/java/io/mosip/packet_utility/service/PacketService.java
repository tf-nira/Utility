package io.mosip.packet_utility.service;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public interface PacketService {

    public void getPacketNIN () throws Exception;
    public void getNINStatus () throws Exception;
    public void updateIdentity () throws  Exception;
    public void getResidenceStatus() throws  Exception;
    public void getAge() throws  Exception;
    public void getPrn() throws  Exception;
	public void getIdaNINStatus() throws Exception;
    public void getIdaNINExceptionBio() throws Exception;
	public void reissueCredentials(List<String> nins);
}
