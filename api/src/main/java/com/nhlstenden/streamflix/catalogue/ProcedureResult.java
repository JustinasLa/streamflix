package com.nhlstenden.streamflix.catalogue;

public class ProcedureResult
{
    private static final String OK_RESULT = "OK";

    private final String result;
    private final Integer createdId;

    public ProcedureResult(String result, Integer createdId)
    {
        this.result = result;
        this.createdId = createdId;
    }

    public String getResult()
    {
        return this.result;
    }

    public Integer getCreatedId()
    {
        return this.createdId;
    }

    public boolean isOk()
    {
        return OK_RESULT.equals(this.result);
    }
}
