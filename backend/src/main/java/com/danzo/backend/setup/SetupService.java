package com.danzo.backend.setup;



import com.danzo.backend.shared.SetupAlreadyExistsException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SetupService {
    private final SetupRepo setupRepo;

    public SetupService(SetupRepo setupRepo) {
        this.setupRepo = setupRepo;
    }

    public SetupResponse create(Long userId, CreateSetupRequest request){
        String name = request.name().trim();
        if(setupRepo.existsByUserIdAndNameIgnoreCase(userId,name)){
            throw new SetupAlreadyExistsException();
        }
        Setup toSave = new Setup(userId,name);
        setupRepo.save(toSave);
        return toResponse(toSave);

    }
    public List<SetupResponse> list(Long userId){

        List<SetupResponse> responses = new ArrayList<>();
        for(Setup setup : setupRepo.findAllByUserId(userId)){
            SetupResponse setupResponse = toResponse(setup);
            responses.add(setupResponse);
        }
        return responses;
    }

    private SetupResponse toResponse(Setup setup) {
        return new SetupResponse(
                setup.getId(),
                setup.getName()
        );
    }
}
