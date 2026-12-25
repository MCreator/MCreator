<#if data.movementType == "ground">
<#include "aiconditions.java.ftl">
this.goalSelector.addGoal(${cbi+1}, new OpenDoorGoal(this, true)<@conditionCode field$condition/>);
</#if>