package com.nhlstenden.streamflix.account;

import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName("message")
public class MessageResponse
{
    private String message;

    public MessageResponse()
    {
    }

    public MessageResponse(String message)
    {
        this.message = message;
    }

    public String getMessage()
    {
        return this.message;
    }

    public void setMessage(String message)
    {
        this.message = message;
    }
}
